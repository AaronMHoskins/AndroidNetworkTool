package com.example.wifipoc

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context

import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.NetworkSpecifier
import android.net.wifi.ScanResult
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.net.wifi.WifiManager.ScanResultsCallback
import android.net.wifi.WifiNetworkSpecifier.Builder
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.wifipoc.ui.navigation.NetworkNavigationStack
import com.example.wifipoc.ui.theme.WifiPOCTheme
import com.example.wifipoc.viewmodel.NetworkViewModel


class MainActivity : ComponentActivity() {
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    var isFineLocationPermissionGranted = false
    var isNearbyWifDevicePermissionGranted = false
    var cm: ConnectivityManager?  = null
    lateinit var networkViewModel: NetworkViewModel

    val wifiStateReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            val wifiState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
            if(::networkViewModel.isInitialized) {
                networkStateChange(wifiState)
                networkViewModel.updateNetworkAvailability(wifiState == WifiManager.WIFI_STATE_ENABLED)
                if(wifiState == WifiManager.WIFI_STATE_ENABLED){
                    val wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        wifiManager.registerScanResultsCallback(mainExecutor,
                        object : ScanResultsCallback() {
                            @SuppressLint("MissingPermission")
                            @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                            override fun onScanResultsAvailable() {
                                // Handle new scan results here
                                val results: MutableList<ScanResult?>? = wifiManager.getScanResults()
                            }
                        })
                    }
                    wifiManager.startScan()
                }
            }
        }
    }

    val wifiAvailableNetworksReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        override fun onReceive(context: Context?, intent: Intent) {
            Log.d("WIFI_SCANNER", "Received Results")
            val success = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
            if (context != null) {
                if (success) {
                    val wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
                    val results = wifiManager.scanResults
                    if (results != null) {
                        networkViewModel.updateAvailableNetworks(results)
                        val currentNetwork = results.filter { result ->  result.BSSID == wifiManager.connectionInfo.bssid }
                        if(currentNetwork.isNotEmpty()){
                            networkViewModel.updateCurrentNetworkInfo(currentNetwork[0])
                        }
                    } else {
                        Log.d("WIFI_SCANNER", "null RESULTS")
                    }
                }
            }
        }
    }

    val addWifiPostReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!intent.action.equals(WifiManager.ACTION_WIFI_NETWORK_SUGGESTION_POST_CONNECTION)) {
                confirmNetworkAdded(networkViewModel.ssidToAdd.value?:"")
                return;
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        networkViewModel = ViewModelProvider(this)[NetworkViewModel::class.java]
        // Permissions
        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            isFineLocationPermissionGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: isFineLocationPermissionGranted
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                isNearbyWifDevicePermissionGranted =
                    permissions[Manifest.permission.NEARBY_WIFI_DEVICES] ?: isNearbyWifDevicePermissionGranted
            }
            if (isFineLocationPermissionGranted || isNearbyWifDevicePermissionGranted) {
                if (isFineLocationPermissionGranted) {
                    Log.e("WIFI_SCANNER", "::: --- Location Permission Granted ---:::")

                }
                if (isNearbyWifDevicePermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Log.e("WIFI_SCANNER", "::: --- Location Nearby Wifi Device Granted ---:::")
                }
                populateNetworkInfo()
            }
        }
        requestPermissionsAndStartScan()

        cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager?
        val filter = IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION)
        registerReceiver(wifiStateReceiver, filter)
        val intentFilter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        registerReceiver(wifiAvailableNetworksReceiver, intentFilter)
        val handlerIntentFilter =  IntentFilter(WifiManager.ACTION_WIFI_NETWORK_SUGGESTION_POST_CONNECTION)
        registerReceiver(addWifiPostReceiver, handlerIntentFilter)

        networkViewModel.userTriggerAppNetwork.observe(this) {
            val ssid = networkViewModel.ssidToAdd.value
            val password = networkViewModel.networkPassword.value
            if(ssid != null && password != null) {
                connectToNetwork(
                    ssid = ssid,
                    password = password
                )
            }
        }

        networkViewModel.wifiNetworkState.observe(this) {
            displayNewNetworkState(it?:"")
        }

        setContent {
            WifiPOCTheme {
                MaterialTheme {
                    NetworkNavigationStack(networkViewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(wifiStateReceiver)
        unregisterReceiver(wifiAvailableNetworksReceiver)
    }

    private fun requestPermissionsAndStartScan() {
        isFineLocationPermissionGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isNearbyWifDevicePermissionGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.NEARBY_WIFI_DEVICES
            ) == PackageManager.PERMISSION_GRANTED
        }


        val permissionRequestList = ArrayList<String>()

        if (!isFineLocationPermissionGranted) {
            permissionRequestList.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!isNearbyWifDevicePermissionGranted) {
                permissionRequestList.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        }
        if (permissionRequestList.isNotEmpty()) {
            permissionLauncher.launch(permissionRequestList.toTypedArray())
        } else {
            populateNetworkInfo()
        }
    }

    fun populateNetworkInfo() {
        updateWifiRadioStatus()
    }

    fun updateWifiRadioStatus() {
        if (::networkViewModel.isInitialized) {
            val isConnected = isWifiConnected()
            networkViewModel.updateNetworkAvailability(isConnected)
            Log.d("WIFI_SCANNER", "isConnected = ${if(isConnected) "true" else "false"}")
        }
    }


    fun isWifiConnected() : Boolean {
        if(cm != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val network: Network = cm?.activeNetwork ?: return false
                val capabilities = cm?.getNetworkCapabilities(network)
                val returnValue = capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                Log.d("WIFI_SCANNER", "isWifiConnected = ${if(returnValue) "true" else "false"}")
                return returnValue
            } else {
                val networkInfo = cm?.activeNetworkInfo ?: return false
                return networkInfo.isConnected && networkInfo.type == ConnectivityManager.TYPE_WIFI
            }
        } else {
            Log.d("WIFI_SCANNER", "isWifiConnected = CM IS NULL")

        }
        return false
    }

    fun connectToNetwork(ssid : String, password : String, isP2PConnection : Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            if(isP2PConnection) {
                connectToWiFi(ssid, password)
            } else {
                suggestToOSWiFiConnection(ssid, password)
            }
        } else {
            legacyConnectToWiFi(ssid, password)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun suggestToOSWiFiConnection(ssid :String, password : String) {
        val suggestion2 = WifiNetworkSuggestion.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password)
            .setIsAppInteractionRequired(true) // Optional (Needs location permission)
            .build()

        val suggestionsList = arrayListOf(suggestion2)


        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val status = wifiManager.addNetworkSuggestions(suggestionsList)


        if (status != WifiManager.STATUS_NETWORK_SUGGESTIONS_SUCCESS) {
            // do error handling here

        }

    }

    @Suppress("DEPRECATION")
    private fun legacyConnectToWiFi(ssid: String, password: String) {
        // Configure the network
        val wifiConfig = WifiConfiguration()
        wifiConfig.SSID = "\"$ssid\"" // SSID needs to be enclosed in double quotes

        // WPA/WPA2 network
        wifiConfig.preSharedKey = "\"$password\""

        // Add and connect to the network
        val wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
        val networkId = wifiManager.addNetwork(wifiConfig)
        wifiManager.enableNetwork(networkId, true)
        confirmNetworkAdded(ssid)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun connectToWiFi(ssid: String, password: String) {
        val specifier: NetworkSpecifier = Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password)
            .build()

        val request: NetworkRequest = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .setNetworkSpecifier(specifier)
            .build()



        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                cm?.bindProcessToNetwork(network)
                confirmNetworkAdded(ssid)
            }

            override fun onUnavailable() {
                // This is to stop the looping request for OnePlus & Xiaomi models
                cm?.bindProcessToNetwork(null)
                cm?.unregisterNetworkCallback(this)
                // Here you can have a fallback option to show a 'Please connect manually' page with an Intent to the Wifi settings
            }
        }
        cm?.requestNetwork(request, networkCallback)
    }

    fun networkStateChange(wifiState : Int) {
        networkViewModel.updateNetworkState(
            when(wifiState) {
            WifiManager.WIFI_STATE_DISABLING -> "Disabling"
            WifiManager.WIFI_STATE_ENABLING -> "Enabling"
            WifiManager.WIFI_STATE_ENABLED -> "Enabled"
            WifiManager.WIFI_STATE_DISABLED -> "Disabled"
            WifiManager.WIFI_STATE_UNKNOWN -> "Unknown"
            else -> "$wifiState" }
        )
    }

    fun confirmNetworkAdded(ssid : String) {
        Toast.makeText(this, "$ssid added the  list", Toast.LENGTH_LONG).show()
    }

    fun displayNewNetworkState(state : String) {
        Toast.makeText(this, "Wifi State ::: $state }])" , Toast.LENGTH_LONG).show()
    }

}


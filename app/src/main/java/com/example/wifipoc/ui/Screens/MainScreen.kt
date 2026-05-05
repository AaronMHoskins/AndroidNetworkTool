package com.example.wifipoc.ui.Screens

import android.content.Intent
import android.net.wifi.ScanResult
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.wifipoc.R
import com.example.wifipoc.ui.components.BodyTextView
import com.example.wifipoc.ui.components.LabelTextView
import com.example.wifipoc.ui.components.NetworkUtilTopAppBar
import com.example.wifipoc.ui.components.PrimaryActionButton
import com.example.wifipoc.ui.components.SecondaryActionButton
import com.example.wifipoc.ui.components.TitleTextView
import com.example.wifipoc.ui.navigation.NetworkScreen
import com.example.wifipoc.ui.theme.WifiPOCTheme
import com.example.wifipoc.viewmodel.NetworkViewModel
import java.text.SimpleDateFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController? = null,
    viewModel : NetworkViewModel = viewModel()) {
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val context = LocalContext.current
    val currentNetwork  by viewModel.currentNetworkInfo.observeAsState()
    WifiPOCTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                NetworkUtilTopAppBar(
                    appTitle = stringResource(R.string.main_screen_title),
                    scrollBehavior = scrollBehavior,
                    showNavigationIcon = false
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                TitleTextView(
                    modifier = Modifier.padding(
                        horizontal = 16.dp, vertical = 16.dp
                    ),
                    contentText =  "Current Connected Network"
                )
                HorizontalDivider(thickness = 2.dp)
                NetworkInfoInfoItem(
                    labelText = "Wifi Radio Status: ",
                    valueText = "${if(viewModel.isWifiNetworkAvailable) "ON" else "OFF"}"
                )
                HorizontalDivider(thickness = 2.dp)
                Spacer(modifier = Modifier.height(16.dp))

                WifiDetailsBox(currentNetwork)
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                        PrimaryActionButton(
                            buttonText = "Show Networks Within Range",
                            onClick = {
                                navController?.navigate(route = NetworkScreen.AvailableNetworksScreen.route)
                            }
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ) {
                            SecondaryActionButton(
                                buttonText = "Turn Wifi Radio On/Off",
                                onClick = {
                                    Log.d("WIFI_SCANNER", "Opening System WIFI settings")
                                    context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkInfoInfoItem(
    labelText: String,
    valueText: String
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
    ) {
        LabelTextView(
            textAlign = TextAlign.Start,
            contentText = labelText
        )
        Spacer(modifier = Modifier.weight(1f))
        BodyTextView(
            textAlign = TextAlign.End,
            contentText = valueText
        )
    }
}

@Composable
fun WifiDetailsBox(
    scanResult: ScanResult? = null,
    ssid: String = "Unknown ssid",
    bssid: String = "00:00:00:00:00:00",
    frequency: Int = 0,
    centerFreq0: Int = 0,
    centerFreq1: Int = 0,
    distanceCm: Int = -1,
    distanceSdCm: Int = -1,
    level: Int = 0,
    timestamp: String = "01/01/1900 at 12:00:00am EST"
) {
    val formatter = SimpleDateFormat("MM/dd/yyyy G 'at' HH:mm:ss z");
    Box() {
        Column() {
            NetworkInfoInfoItem(
                labelText = "SSID",
                valueText = scanResult?.SSID ?: ssid
            )
            NetworkInfoInfoItem(
                labelText = "BSSID",
                valueText = scanResult?.BSSID ?: bssid
            )
            NetworkInfoInfoItem(
                labelText = "Frequency",
                valueText = "${scanResult?.frequency ?: frequency}hz"
            )
            NetworkInfoInfoItem(
                labelText = "Center Frequency 0",
                valueText = "${scanResult?.centerFreq0 ?: centerFreq0}hz"
            )
            NetworkInfoInfoItem(
                labelText = "Center Frequency 1",
                valueText = "${scanResult?.centerFreq1 ?: centerFreq1}hz"
            )
            NetworkInfoInfoItem(
                labelText = "Approximate Distance",
                valueText = "${if (distanceCm > 0) distanceCm else "UNKNOWN"}${if (distanceCm > 0) "cm" else ""}"
            )
            NetworkInfoInfoItem(
                labelText = "Approximate Distance Deviation",
                valueText = "${if (distanceSdCm > 0) distanceSdCm else "UNKNOWN"}${if (distanceCm > 0) "cm" else ""}"
            )
            NetworkInfoInfoItem(
                labelText = "Signal Strength",
                valueText = "${scanResult?.level ?: level}dBm"
            )
            NetworkInfoInfoItem(
                labelText = "Last Boot",
                valueText = "${if (scanResult != null) formatter.format(scanResult?.timestamp) else timestamp}"
            )
        }
    }
}

@Preview
@Composable
fun PreviewMainScreen() {
    MainScreen()
}
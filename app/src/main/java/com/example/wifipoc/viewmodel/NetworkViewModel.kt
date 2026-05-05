package com.example.wifipoc.viewmodel

import android.net.Network
import android.net.wifi.ScanResult
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class NetworkViewModel : ViewModel() {
    var isWifiNetworkAvailable by mutableStateOf(false)
        private set
    val _wifiNetworkState = MutableLiveData<String?>()
    val wifiNetworkState  : LiveData<String?> = _wifiNetworkState
    val _availableNetworks = MutableLiveData<List<ScanResult?>>()
    val availableNetworks : LiveData<List<ScanResult?>> = _availableNetworks
    val _currentNetworkInfo = MutableLiveData<ScanResult?>()
    val currentNetworkInfo : LiveData<ScanResult?> = _currentNetworkInfo
    val _currentPassword = MutableLiveData<String?>()
    val currentPassword : LiveData<String?> = _currentPassword
    val _networkPassword = MutableLiveData<String?>()
    val networkPassword : LiveData<String?> = _networkPassword
    val _ssidToAdd = MutableLiveData<String?>()
    val ssidToAdd : LiveData<String?> = _ssidToAdd
    val _userTriggerAppNetwork = MutableLiveData<Boolean?>()
    val userTriggerAppNetwork : LiveData<Boolean?> = _userTriggerAppNetwork
    val connectedNetworkInfo = MutableLiveData<Network>()
    val _selectedNetworkInfo = MutableLiveData<ScanResult?>()
    val selectedNetworkInfo : LiveData<ScanResult?> = _selectedNetworkInfo

    fun updateNetworkAvailability(isAvailable : Boolean) {
        isWifiNetworkAvailable = isAvailable
        Log.d("WIFI_SCANNER", "wifiNetworkAvailable.value= ${isWifiNetworkAvailable}")

    }

    fun updateNetworkState(state : String) {
        _wifiNetworkState.value =state
    }

    fun updateAvailableNetworks(networkList : List<ScanResult?>?) {
        if(networkList != null) {
            _availableNetworks.value = networkList
        }
    }

    fun updateCurrentNetworkInfo(networkInfo: ScanResult?) {
        if(networkInfo != null) {
            _currentNetworkInfo.value = networkInfo
        }
    }

    fun updateSelectedNetworkInfo(networkInfo: ScanResult?) {
        if(networkInfo != null) {
            _selectedNetworkInfo.value = networkInfo
        }
    }

    fun updateCurrentPassword(password : String){
        _currentPassword.value = password
    }

    fun updateNetworkPassword(password : String){
        _networkPassword.value = password
    }

    fun updateSsidToAdd(ssid : String?){
        _ssidToAdd.value = ssid
    }

    fun updateSuggestionList() {
        _userTriggerAppNetwork.value = true
    }
}
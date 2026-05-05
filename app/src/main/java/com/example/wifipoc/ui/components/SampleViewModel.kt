package com.example.wifipoc.ui.components

import android.net.wifi.ScanResult
import com.example.wifipoc.viewmodel.NetworkViewModel
import com.google.gson.Gson

val json = "{\"BSSID\":\"ea:2b:7c:d7:9b:11\",\"SSID\":\"SampleScanResult\",\"anqpDomainId\":0,\"capabilities\":\"[WPA2-PSK-CCMP-128][RSN-PSK+PSK-SHA256+SAE+FT/SAE-CCMP-128][RSN-SAE+FT/SAE-CCMP-128][ESS][MFPC][RSNO]\",\"centerFreq0\":5775,\"centerFreq1\":0,\"channelWidth\":2,\"distanceCm\":-1,\"distanceSdCm\":-1,\"flags\":0,\"frequency\":5765,\"hessid\":0,\"informationElements\":[{\"bytes\":[70,66,73,115,117,114,118,101,105,108,108,97,110,99,101,118,97,110,49],\"id\":0},{\"bytes\":[-116,18,-104,36,-80,72,96,108],\"id\":1},{\"bytes\":[85,83,32,36,4,30,52,4,24,100,12,24,-107,5,30,0],\"id\":7},{\"bytes\":[1,0,0,15,-84,4,1,0,0,15,-84,4,4,0,0,15,-84,2,0,15,-84,6,0,15,-84,8,0,15,-84,9,-116,0],\"id\":48},{\"bytes\":[3,0,30,0,0],\"id\":11},{\"bytes\":[115,0,0,0,0],\"id\":70},{\"bytes\":[-66,-61,1],\"id\":54},{\"bytes\":[-128,0],\"id\":59},{\"bytes\":[-17,1,3,-1,-1,-1,-1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0],\"id\":45},{\"bytes\":[-103,7,4,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0],\"id\":61},{\"bytes\":[4,0,10,10,1,0,1,64],\"id\":127},{\"bytes\":[2,-22,7,4,21,21,18,33,0,0,0,0,0,0,0,0,0],\"id\":69},{\"bytes\":[-80,1,-128,51,-86,-1,0,0,-86,-1,0,0],\"id\":191},{\"bytes\":[1,-101,0,-4,-1],\"id\":192},{\"bytes\":[2,60,60,60],\"id\":195},{\"bytes\":[32],\"id\":244},{\"bytes\":[0,80,-14,2,1,1,-127,0,3,-92,0,0,39,-92,0,0,66,67,94,0,98,50,47,0],\"id\":221},{\"bytes\":[80,111,-102,41,1,0,0,15,-84,4,1,0,0,15,-84,4,2,0,0,15,-84,8,0,15,-84,9,-116,0],\"id\":221},{\"bytes\":[80,111,-102,43,32],\"id\":221}],\"level\":-33,\"numUsage\":0,\"operatorFriendlyName\":\"\",\"seen\":1777668390474,\"timestamp\":765848366603,\"untrusted\":false,\"venueName\":\"\",\"wifiSsid\":{\"octets\":{\"buf\":[70,66,73,115,117,114,118,101,105,108,108,97,110,99,101,118,97,110,49,0,0,0,0,0,0,0,0,0,0,0,0,0],\"count\":19}}}"
val scanResult = Gson().fromJson<ScanResult>(json, ScanResult::class.java)

val sampleViewModel = NetworkViewModel().apply {
    updateCurrentNetworkInfo(scanResult)
    updateAvailableNetworks(listOf(scanResult, scanResult))
    updateNetworkAvailability(true)
    updateSsidToAdd(scanResult.SSID)
}
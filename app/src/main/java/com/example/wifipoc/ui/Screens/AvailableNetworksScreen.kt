package com.example.wifipoc.ui.Screens

import android.net.wifi.ScanResult
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.wifipoc.ui.components.TextActionButton
import com.example.wifipoc.ui.components.TitleTextView
import com.example.wifipoc.ui.navigation.NetworkScreen
import com.example.wifipoc.ui.theme.WifiPOCTheme
import com.example.wifipoc.viewmodel.NetworkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvailableNetworksScreen(navController: NavController? = null, viewModel: NetworkViewModel = viewModel()) {
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val networkList by viewModel.availableNetworks.observeAsState()
    WifiPOCTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                NetworkUtilTopAppBar(
                    appTitle = stringResource(R.string.available_network_screen_title),
                    onNavigationIconClicked = { navController?.popBackStack() },
                    scrollBehavior = scrollBehavior,
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                TitleTextView(
                    contentText = "Current Available Networks"
                )
                HorizontalDivider(thickness = 2.dp)
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(thickness = 2.dp)
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)) {
                    NetworkList(
                        scannedWiFiList = networkList?.distinctBy { it?.BSSID },
                        viewModel= viewModel)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier
                    .fillMaxWidth()) {
                    Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                        PrimaryActionButton(
                            buttonText = "Connect To Selected Network",
                            onClick = {
                                navController?.navigate(route = NetworkScreen.AddNetworkScreen.route)
                            }
                        )
                        SecondaryActionButton(
                            buttonText = "Selected Network Details",
                            onClick = {
                                navController?.navigate(route = NetworkScreen.DetailsScreen.route)
                            }

                        )
                        TextActionButton(
                            buttonText = "Manually Add Network",
                            onClick = {
                                viewModel.updateSsidToAdd(null)
                                navController?.navigate(route = NetworkScreen.AddNetworkScreen.route)
                            }
                        )
                    }

                }
            }
        }
    }
}

@Composable
fun NetworkList(scannedWiFiList: List<ScanResult?>?, viewModel: NetworkViewModel = viewModel()) {
    if (scannedWiFiList != null) {
        var selectedBssid by remember { mutableStateOf("") }
        LazyColumn() {
            items(
                items = scannedWiFiList,
                key = {it?.BSSID!!}) { wifiNetwork ->
                val backgroundColor = if (selectedBssid == wifiNetwork?.BSSID?:"NuN") MaterialTheme.colorScheme.inversePrimary else MaterialTheme.colorScheme.background
                Row(){
                NetworkItem(
                    scanResult = wifiNetwork,
                    viewModel = viewModel,
                    backgroundColor = backgroundColor,
                    modifier = Modifier.background(backgroundColor)
                        .selectable(
                            selected = selectedBssid == "${wifiNetwork?.BSSID}",
                            onClick = {
                                selectedBssid = wifiNetwork?.BSSID!!
                                viewModel.updateSelectedNetworkInfo(wifiNetwork)
                                viewModel.updateSsidToAdd(wifiNetwork?.SSID?:"")
                                Log.d("WIFI_SCANNER", "::: --- selected ssid = ${selectedBssid} ---:::")
                            }

                        )
                    )
                    }
            }
        }
    }
}

@Preview
@Composable
fun NetworkItem(
    scanResult: ScanResult? = null,
    viewModel: NetworkViewModel = viewModel(),
    ssid: String = "Unknown ssid",
    bssid: String = "00:00:00:00:00:00",
    frequency: Int = 0,
    level: Int = 0,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    modifier : Modifier = Modifier
) {
    Box(modifier = modifier)
     {
        Column{
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .background(backgroundColor)
                    .fillMaxWidth()

            ) {
                LabelTextView(
                    textAlign = TextAlign.Start,
                    contentText = scanResult?.SSID ?: ssid
                )
                Spacer(modifier = Modifier.weight(1f))
                BodyTextView(
                    textAlign = TextAlign.End,
                    contentText = "${scanResult?.frequency ?: frequency} hz"
                )
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .background(backgroundColor)
                    .fillMaxWidth()
            ) {
                BodyTextView(
                    textAlign = TextAlign.Start,
                    contentText = "${scanResult?.BSSID ?: bssid}"
                )
                Spacer(modifier = Modifier.weight(1f))
                BodyTextView(
                    textAlign = TextAlign.End,
                    contentText = "{${scanResult?.level ?: level} dBm"
                )
            }
            HorizontalDivider(thickness = 2.dp)
        }
    }

}

@Preview
@Composable
fun PreviewAvailableNetworksScreen() {
    AvailableNetworksScreen()
}

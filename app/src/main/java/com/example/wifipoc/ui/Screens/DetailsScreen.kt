package com.example.wifipoc.ui.Screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.wifipoc.R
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
fun DetailsScreen(
    navController: NavController? = null,
    viewModel : NetworkViewModel = viewModel()) {
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val context = LocalContext.current
    val currentNetwork by viewModel.selectedNetworkInfo.observeAsState()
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
                    contentText =  "Selected Network"
                )
                HorizontalDivider(thickness = 2.dp)

                WifiDetailsBox(currentNetwork)
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                        PrimaryActionButton(
                            buttonText = "Add Network",
                            onClick = {
                                viewModel.updateSsidToAdd(currentNetwork?.SSID)
                                viewModel.updateSelectedNetworkInfo(currentNetwork)
                                navController?.navigate(route = NetworkScreen.AddNetworkScreen.route)
                            }
                        )

                            SecondaryActionButton(
                                buttonText = "Return to List",
                                onClick = {
                                    Log.d("WIFI_SCANNER", "Opening System WIFI settings")
                                    navController?.popBackStack()
                                }
                            )

                    }
                }
            }
        }
    }
}


@Preview
@Composable
fun PreviewDetailsScreen() {
    MainScreen()
}
package com.example.wifipoc.ui.Screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.wifipoc.R

import com.example.wifipoc.ui.components.NetworkUtilTopAppBar
import com.example.wifipoc.ui.components.PasswordTextField
import com.example.wifipoc.ui.components.PrimaryActionButton
import com.example.wifipoc.ui.components.SecondaryActionButton
import com.example.wifipoc.ui.components.StandardTextField
import com.example.wifipoc.ui.components.TitleTextView
import com.example.wifipoc.ui.components.sampleViewModel
import com.example.wifipoc.ui.navigation.NetworkScreen
import com.example.wifipoc.ui.theme.WifiPOCTheme
import com.example.wifipoc.viewmodel.NetworkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNetworkScreen(navController: NavController? = null, networkViewModel: NetworkViewModel = viewModel() ){
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    WifiPOCTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                NetworkUtilTopAppBar(
                    appTitle = stringResource(R.string.add_network_screen_title),
                    onNavigationIconClicked = {navController?.popBackStack()},
                    scrollBehavior = scrollBehavior,
                )
            }
        ) { innerPadding ->
            Column( modifier = Modifier.padding(innerPadding)) {
                    TitleTextView(
                        contentText = "Add Network To System Wifi Choices",
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box{
                        Column {
                            StandardTextField(
                                predefinedInputText = networkViewModel.ssidToAdd.value,
                                placeholderText = "Ssid",
                                labelText = "SSID to add to suggested networks",
                                onTextChanged = { value ->
                                    networkViewModel.updateSsidToAdd(value)
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PasswordTextField(
                                onTextChanged = { value ->
                                    networkViewModel.updateNetworkPassword(value)
                                }
                            )
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                            PrimaryActionButton(
                                buttonText = "Add Network",
                                onClick = {
                                    networkViewModel.updateSuggestionList()
                                }
                            )
                            SecondaryActionButton(
                                buttonText = "Cancel",
                                onClick = {
                                    navController?.navigate(route = NetworkScreen.AvailableNetworksScreen.route)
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
fun PreviewAddNetworkScreen() {
    AddNetworkScreen()
}
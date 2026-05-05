package com.example.wifipoc.ui.navigation

sealed class NetworkScreen(val route : String) {
    object MainScreen : NetworkScreen("main_screen")
    object AvailableNetworksScreen : NetworkScreen("available_network_screen")
    object AddNetworkScreen : NetworkScreen("add_network_screen")
    object DetailsScreen : NetworkScreen("details_screen")
}
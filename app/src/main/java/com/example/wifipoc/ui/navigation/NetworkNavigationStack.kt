package com.example.wifipoc.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wifipoc.ui.Screens.AddNetworkScreen
import com.example.wifipoc.ui.Screens.AvailableNetworksScreen
import com.example.wifipoc.ui.Screens.DetailsScreen
import com.example.wifipoc.ui.Screens.MainScreen
import com.example.wifipoc.viewmodel.NetworkViewModel

@Composable
fun NetworkNavigationStack(viewModel : NetworkViewModel = viewModel() ) {
    val navigationController = rememberNavController()

    NavHost(
        navController = navigationController,
        startDestination = NetworkScreen.MainScreen.route){
        composable(route = NetworkScreen.MainScreen.route ) {
            MainScreen(
                navController = navigationController,
                viewModel = viewModel,)

        }
        composable(NetworkScreen.AvailableNetworksScreen.route){
            AvailableNetworksScreen(navController = navigationController, viewModel = viewModel, )
        }
        composable(NetworkScreen.AddNetworkScreen.route) {
            AddNetworkScreen(navController = navigationController,networkViewModel = viewModel, )
        }
        composable(NetworkScreen.DetailsScreen.route) {
            DetailsScreen(navController = navigationController, viewModel = viewModel)
        }
    }
}
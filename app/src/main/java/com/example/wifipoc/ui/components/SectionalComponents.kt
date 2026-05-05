package com.example.wifipoc.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkUtilTopAppBar(
    appTitle : String,
    scrollBehavior: TopAppBarScrollBehavior,
    showSearchIcon : Boolean = false,
    showNavigationIcon : Boolean = true,
    onSearchIconClicked : () -> Unit = {},
    onNavigationIconClicked : () -> Unit = {}){
    LargeTopAppBar(
        title = { Text(appTitle) },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
            navigationIconContentColor = MaterialTheme.colorScheme.inversePrimary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.inversePrimary
        ),
        navigationIcon = {
            if(showNavigationIcon) {
                IconButton(onClick = onNavigationIconClicked) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            if(showSearchIcon) {
                IconButton(onClick = onSearchIconClicked) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun PreviewNetworkUtilTopAppBar() {
    val title = "Screen Title"
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    NetworkUtilTopAppBar(
        appTitle = title,
        scrollBehavior = scrollBehavior,
    )
}
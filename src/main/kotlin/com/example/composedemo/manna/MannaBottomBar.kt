package com.example.composedemo.manna

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaBottomBar(
    activeScreen: ActiveScreen,
    onSelectRead: () -> Unit,
    onSelectHighlights: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    ShortNavigationBar {
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Reader,
            onClick = onSelectRead,
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Read") },
        )
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Highlights,
            onClick = onSelectHighlights,
            icon = { Icon(Icons.Filled.Star, contentDescription = null) },
            label = { Text("Highlights") },
        )
        ShortNavigationBarItem(
            selected = activeScreen is ActiveScreen.Settings,
            onClick = onSelectSettings,
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Settings") },
        )
    }
}

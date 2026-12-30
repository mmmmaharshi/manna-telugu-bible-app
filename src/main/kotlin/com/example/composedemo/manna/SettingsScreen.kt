package com.example.composedemo.manna

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                // Expressive TopAppBar requires a non-null subtitle slot.
                subtitle = {},
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            ListItem(
                modifier = Modifier.toggleable(
                    value = darkTheme,
                    role = Role.Switch,
                    onValueChange = onDarkThemeChange,
                ),
                content = { Text("Dark theme") },
                supportingContent = { Text(if (darkTheme) "On" else "Off") },
                trailingContent = {
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = null,
                    )
                },
            )
        }
    }
}

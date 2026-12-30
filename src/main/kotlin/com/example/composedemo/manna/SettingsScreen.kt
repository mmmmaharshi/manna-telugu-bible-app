package com.example.composedemo.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.DarkMode
import io.github.hlcaptain.symbols.material.rounded.vectors.LightMode
import io.github.hlcaptain.symbols.material.rounded.vectors.WifiOff

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                },
                subtitle = {
                    Text(
                        text = "Appearance and offline reading",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsHeading("Reading appearance")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                ListItem(
                    modifier = Modifier.toggleable(
                        value = darkTheme,
                        role = Role.Switch,
                        onValueChange = onDarkThemeChange,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = if (darkTheme) {
                                Icons.Rounded.Filled.DarkMode
                            } else {
                                Icons.Rounded.LightMode
                            },
                            contentDescription = null,
                        )
                    },
                    content = {
                        Text("Dark theme", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("Use a dark background for reading")
                    },
                    trailingContent = {
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = null,
                        )
                    },
                )
            }
            SettingsHeading("Offline reading")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                ListItem(
                    leadingContent = {
                        Icon(Icons.Rounded.WifiOff, contentDescription = null)
                    },
                    content = {
                        Text("Offline Bible", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("Read the Bible without an internet connection.")
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

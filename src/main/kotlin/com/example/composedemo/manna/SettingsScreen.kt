package com.example.composedemo.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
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
    verseFontSize: Float,
    onVerseFontSizeChange: (Float) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "సెట్టింగ్‌లు",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                },
                subtitle = {
                    Text(
                        text = "రూపం మరియు ఆఫ్‌లైన్ పఠనం",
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
            SettingsHeading("పఠన రూపం")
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
                        Text("డార్క్ థీమ్", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("చదవడానికి డార్క్ నేపథ్యాన్ని ఉపయోగించండి")
                    },
                    trailingContent = {
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = null,
                        )
                    },
                )
            }
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "వచనాల ఫాంట్ పరిమాణం",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                        Text(
                            text = "${verseFontSize.roundToInt()} sp",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Text(
                        text = "వచన పాఠ్యానికి మాత్రమే వర్తిస్తుంది",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    val sliderState = rememberSliderState(
                        value = verseFontSize,
                        steps = 7,
                        trackRange = MIN_VERSE_FONT_SIZE..MAX_VERSE_FONT_SIZE,
                    )
                    LaunchedEffect(verseFontSize) {
                        sliderState.value = verseFontSize
                    }
                    Slider(
                        state = sliderState,
                        onValueChange = { value ->
                            sliderState.value = value
                            onVerseFontSizeChange(value)
                        },
                    )
                }
            }
            SettingsHeading("ఆఫ్‌లైన్ పఠనం")
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                ListItem(
                    leadingContent = {
                        Icon(Icons.Rounded.WifiOff, contentDescription = null)
                    },
                    content = {
                        Text("ఆఫ్‌లైన్ బైబిల్", style = MaterialTheme.typography.titleMediumEmphasized)
                    },
                    supportingContent = {
                        Text("ఇంటర్నెట్ కనెక్షన్ లేకుండా బైబిల్ చదవండి.")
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

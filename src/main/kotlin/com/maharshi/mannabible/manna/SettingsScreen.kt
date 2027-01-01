package com.maharshi.mannabible.manna

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.DarkMode
import io.github.hlcaptain.symbols.material.rounded.vectors.Info
import io.github.hlcaptain.symbols.material.rounded.vectors.LightMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    verseFontSize: Float,
    onVerseFontSizeChange: (Float) -> Unit,
    onOpenAbout: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "సెట్టింగులు",
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                subtitle = {
                    Text(
                        text = "రూపం మరియు పఠనం",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onOpenAbout()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "గురించి",
                        )
                    }
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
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
                        onValueChange = { enabled ->
                            haptic.performHapticFeedback(
                                if (enabled) {
                                    HapticFeedbackType.ToggleOn
                                } else {
                                    HapticFeedbackType.ToggleOff
                                },
                            )
                            onDarkThemeChange(enabled)
                        },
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "వచనాల పాఠ్య పరిమాణం",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            modifier = Modifier.weight(1f),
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
                        modifier = Modifier.semantics {
                            contentDescription = "వచనాల పాఠ్య పరిమాణం"
                            stateDescription = "${verseFontSize.roundToInt()} sp"
                        },
                    )
                }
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
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .semantics { heading() },
    )
}

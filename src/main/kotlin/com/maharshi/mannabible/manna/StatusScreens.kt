package com.maharshi.mannabible.manna

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Filled
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.ErrorOutline
import io.github.hlcaptain.symbols.material.rounded.vectors.MenuBook
import io.github.hlcaptain.symbols.material.rounded.vectors.Refresh

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingScreen() {
    Scaffold { innerPadding ->
        MannaStatusPanel(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            icon = Icons.Rounded.Filled.MenuBook,
            modifier = Modifier.padding(innerPadding),
        ) {
            Spacer(Modifier.height(24.dp))
            ContainedLoadingIndicator()
            Spacer(Modifier.height(24.dp))
            Text(
                text = "బైబిల్ లోడ్ అవుతోంది…",
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier =
                    Modifier.semantics {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                    },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ErrorScreen(onRetry: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Scaffold { innerPadding ->
        MannaStatusPanel(
            shape = MaterialShapes.Cookie6Sided.toShape(),
            containerColor = MaterialTheme.colorScheme.errorContainer,
            icon = Icons.Rounded.ErrorOutline,
            modifier = Modifier.padding(innerPadding),
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = "బైబిల్‌ను లోడ్ చేయడం సాధ్యపడలేదు.",
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "మళ్లీ ప్రయత్నించడానికి బటన్‌ను నొక్కండి.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onRetry()
                },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text("మళ్లీ ప్రయత్నించండి", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

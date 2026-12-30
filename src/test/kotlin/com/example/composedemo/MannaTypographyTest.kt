package com.example.composedemo

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MannaTypographyTest {
    @Test
    fun allTypographyStylesUseGoogleSans() {
        val styles = listOf(
            MannaTypography.displayLarge,
            MannaTypography.displayMedium,
            MannaTypography.displaySmall,
            MannaTypography.headlineLarge,
            MannaTypography.headlineMedium,
            MannaTypography.headlineSmall,
            MannaTypography.titleLarge,
            MannaTypography.titleMedium,
            MannaTypography.titleSmall,
            MannaTypography.bodyLarge,
            MannaTypography.bodyMedium,
            MannaTypography.bodySmall,
            MannaTypography.labelLarge,
            MannaTypography.labelMedium,
            MannaTypography.labelSmall,
            MannaTypography.displayLargeEmphasized,
            MannaTypography.displayMediumEmphasized,
            MannaTypography.displaySmallEmphasized,
            MannaTypography.headlineLargeEmphasized,
            MannaTypography.headlineMediumEmphasized,
            MannaTypography.headlineSmallEmphasized,
            MannaTypography.titleLargeEmphasized,
            MannaTypography.titleMediumEmphasized,
            MannaTypography.titleSmallEmphasized,
            MannaTypography.bodyLargeEmphasized,
            MannaTypography.bodyMediumEmphasized,
            MannaTypography.bodySmallEmphasized,
            MannaTypography.labelLargeEmphasized,
            MannaTypography.labelMediumEmphasized,
            MannaTypography.labelSmallEmphasized,
        )

        assertNotEquals(FontFamily.Default, GoogleSansFamily)
        styles.forEach { style: TextStyle ->
            assertEquals(GoogleSansFamily, style.fontFamily)
        }
    }
}

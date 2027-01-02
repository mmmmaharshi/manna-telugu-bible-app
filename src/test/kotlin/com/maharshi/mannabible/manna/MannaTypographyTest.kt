package com.maharshi.mannabible.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MannaTypographyTest {
    @Test
    fun allTypographyStylesUseTeluguFontAndMetrics() {
        val styles =
            listOf(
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

        assertTypographyStyles(styles)
    }

    private fun assertTypographyStyles(styles: List<TextStyle>) {
        styles.forEach { style ->
            assertEquals(TeluguFontFamily, style.fontFamily)
            assertEquals(0.sp, style.letterSpacing)
            assertTrue(
                "Expected generous line height for ${style.fontSize}",
                style.lineHeight.value >= style.fontSize.value * 1.5f,
            )
        }
    }

    @Test
    fun verseFontScalesSizeAndLineHeight() {
        val style = MannaTypography.bodyLarge.teluguVerse(20f)

        assertEquals(TeluguFontFamily, style.fontFamily)
        val body = MannaTypography.bodyLarge
        assertEquals(20.sp, style.fontSize)
        assertEquals(
            body.lineHeight.value / body.fontSize.value,
            style.lineHeight.value / style.fontSize.value,
            0.001f,
        )
        assertEquals(0.sp, style.letterSpacing)
    }
}

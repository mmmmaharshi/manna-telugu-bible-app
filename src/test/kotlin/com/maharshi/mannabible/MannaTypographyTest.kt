package com.maharshi.mannabible

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Method

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MannaTypographyTest {
    @Test
    fun allTypographyStylesUseTeluguFontAndMetrics() {
        val styles = Typography::class.java.declaredMethods
            .filter { method: Method ->
                method.name.startsWith("get") &&
                    method.parameterCount == 0 &&
                    method.returnType == TextStyle::class.java
            }
            .map { method -> method.invoke(MannaTypography) as TextStyle }

        assertTrue(styles.isNotEmpty())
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
    fun defaultBodyAndTitleStylesHaveTeluguMetrics() {
        val body = MannaTypography.bodyLarge
        val title = MannaTypography.titleLarge

        assertEquals(16.sp, body.fontSize)
        assertEquals(31.sp, body.lineHeight)
        assertEquals(0.sp, body.letterSpacing)
        assertEquals(36.sp, title.lineHeight)
        assertEquals(0.sp, title.letterSpacing)
    }

    @Test
    fun teluguTextUsesRamaneeyaWinReadingMetrics() {
        val style = MannaTypography.bodyLarge.teluguBody()

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(16.sp, style.fontSize)
        assertEquals(31.sp, style.lineHeight)
        assertEquals(0.sp, style.letterSpacing)
        assertEquals(FontWeight.W400, style.fontWeight)
    }

    @Test
    fun verseFontScalesSizeAndLineHeight() {
        val style = MannaTypography.bodyLarge.teluguVerse(20f)

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(20.sp, style.fontSize)
        assertEquals(38.75.sp, style.lineHeight)
        assertEquals(0.sp, style.letterSpacing)
    }

    @Test
    fun teluguTitleUsesRamaneeyaWinAndNoTracking() {
        val style = MannaTypography.titleLarge.teluguTitle()

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(36.sp, style.lineHeight)
        assertEquals(0.sp, style.letterSpacing)
    }

    @Test
    fun emphasizedTitleStylePreservesEmphasisWithTeluguMetrics() {
        val style = MannaTypography.titleLargeEmphasized.teluguTitle()

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(MannaTypography.titleLargeEmphasized.fontWeight, style.fontWeight)
        assertEquals(0.sp, style.letterSpacing)
        assertEquals(36.sp, style.lineHeight)
    }
}

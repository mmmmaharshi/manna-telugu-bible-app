package com.example.composedemo

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Method

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MannaTypographyTest {
    @Test
    fun allTypographyStylesUseRamaneeyaWin() {
        val styles = Typography::class.java.declaredMethods
            .filter { method: Method ->
                method.name.startsWith("get") &&
                    method.parameterCount == 0 &&
                    method.returnType == TextStyle::class.java
            }
            .map { method -> method.invoke(MannaTypography) as TextStyle }

        assertEquals(30, styles.size)
        styles.forEach { style ->
            assertEquals(TeluguFontFamily, style.fontFamily)
        }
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

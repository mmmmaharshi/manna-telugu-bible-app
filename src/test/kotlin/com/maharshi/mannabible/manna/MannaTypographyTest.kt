package com.maharshi.mannabible.manna

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Method

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MannaTypographyTest {
    @Test
    fun allTypographyStylesUseTeluguFontAndMetrics() {
        val styles =
            Typography::class.java.declaredMethods
                .filter { method: Method ->
                    method.name.startsWith("get") &&
                        method.parameterCount == 0 &&
                        method.returnType == TextStyle::class.java
                }.map { method -> method.invoke(MannaTypography) as TextStyle }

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

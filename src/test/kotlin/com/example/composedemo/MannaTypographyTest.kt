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
    fun allTypographyStylesUseGoogleSans() {
        val styles = Typography::class.java.declaredMethods
            .filter { method: Method ->
                method.name.startsWith("get") &&
                    method.parameterCount == 0 &&
                    method.returnType == TextStyle::class.java
            }
            .map { method -> method.invoke(MannaTypography) as TextStyle }

        assertEquals(30, styles.size)
        styles.forEach { style ->
            assertEquals(GoogleSansFamily, style.fontFamily)
        }
    }

    @Test
    fun teluguTextUsesRamaneeyawinReadingMetrics() {
        val style = MannaTypography.bodyLarge.teluguBody()

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(18.sp, style.fontSize)
        assertEquals(35.sp, style.lineHeight)
        assertEquals(0.sp, style.letterSpacing)
        assertEquals(FontWeight.W400, style.fontWeight)
    }

    @Test
    fun teluguTitleUsesNoTrackingAndRegularWeight() {
        val style = MannaTypography.titleLarge.teluguTitle()

        assertEquals(TeluguFontFamily, style.fontFamily)
        assertEquals(36.sp, style.lineHeight)
        assertEquals(0.sp, style.letterSpacing)
        assertEquals(FontWeight.W400, style.fontWeight)
    }
}

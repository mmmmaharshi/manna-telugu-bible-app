package com.maharshi.mannabible

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

internal val TeluguFontFamily = FontFamily(Font(R.font.ramaneeya_win))

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val BaseTypography = Typography(fontFamily = TeluguFontFamily)

private fun TextStyle.teluguDefault(): TextStyle {
    val size = fontSize.value
    val generousLineHeight = when (size) {
        16f -> 31.sp
        22f -> 36.sp
        else -> maxOf(lineHeight.value, size * 1.6f).sp
    }
    return copy(
        fontFamily = TeluguFontFamily,
        letterSpacing = 0.sp,
        lineHeight = generousLineHeight,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MannaTypography = Typography(
    displayLarge = BaseTypography.displayLarge.teluguDefault(),
    displayMedium = BaseTypography.displayMedium.teluguDefault(),
    displaySmall = BaseTypography.displaySmall.teluguDefault(),
    headlineLarge = BaseTypography.headlineLarge.teluguDefault(),
    headlineMedium = BaseTypography.headlineMedium.teluguDefault(),
    headlineSmall = BaseTypography.headlineSmall.teluguDefault(),
    titleLarge = BaseTypography.titleLarge.teluguDefault(),
    titleMedium = BaseTypography.titleMedium.teluguDefault(),
    titleSmall = BaseTypography.titleSmall.teluguDefault(),
    bodyLarge = BaseTypography.bodyLarge.teluguDefault(),
    bodyMedium = BaseTypography.bodyMedium.teluguDefault(),
    bodySmall = BaseTypography.bodySmall.teluguDefault(),
    labelLarge = BaseTypography.labelLarge.teluguDefault(),
    labelMedium = BaseTypography.labelMedium.teluguDefault(),
    labelSmall = BaseTypography.labelSmall.teluguDefault(),
    displayLargeEmphasized = BaseTypography.displayLargeEmphasized.teluguDefault(),
    displayMediumEmphasized = BaseTypography.displayMediumEmphasized.teluguDefault(),
    displaySmallEmphasized = BaseTypography.displaySmallEmphasized.teluguDefault(),
    headlineLargeEmphasized = BaseTypography.headlineLargeEmphasized.teluguDefault(),
    headlineMediumEmphasized = BaseTypography.headlineMediumEmphasized.teluguDefault(),
    headlineSmallEmphasized = BaseTypography.headlineSmallEmphasized.teluguDefault(),
    titleLargeEmphasized = BaseTypography.titleLargeEmphasized.teluguDefault(),
    titleMediumEmphasized = BaseTypography.titleMediumEmphasized.teluguDefault(),
    titleSmallEmphasized = BaseTypography.titleSmallEmphasized.teluguDefault(),
    bodyLargeEmphasized = BaseTypography.bodyLargeEmphasized.teluguDefault(),
    bodyMediumEmphasized = BaseTypography.bodyMediumEmphasized.teluguDefault(),
    bodySmallEmphasized = BaseTypography.bodySmallEmphasized.teluguDefault(),
    labelLargeEmphasized = BaseTypography.labelLargeEmphasized.teluguDefault(),
    labelMediumEmphasized = BaseTypography.labelMediumEmphasized.teluguDefault(),
    labelSmallEmphasized = BaseTypography.labelSmallEmphasized.teluguDefault(),
)

internal fun TextStyle.telugu(lineHeight: TextUnit = this.lineHeight): TextStyle = copy(
    fontFamily = TeluguFontFamily,
    letterSpacing = 0.sp,
    lineHeight = lineHeight,
)

internal fun TextStyle.teluguBody(): TextStyle = telugu(lineHeight = 31.sp).copy(fontSize = 16.sp)

internal fun TextStyle.teluguVerse(fontSizeSp: Float): TextStyle = telugu(
    lineHeight = (fontSizeSp * 31f / 16f).sp,
).copy(fontSize = fontSizeSp.sp)

internal fun TextStyle.teluguTitle(): TextStyle = telugu(lineHeight = 36.sp)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme()
    } else {
        expressiveLightColorScheme()
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = MannaTypography,
        content = content,
    )
}

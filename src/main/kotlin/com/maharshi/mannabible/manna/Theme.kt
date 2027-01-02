package com.maharshi.mannabible.manna

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.maharshi.mannabible.R

internal val TeluguFontFamily = FontFamily(Font(R.font.ramaneeya_win))

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val BaseTypography = Typography(fontFamily = TeluguFontFamily)

private fun TextStyle.teluguDefault(tunedLineHeightSp: Float? = null): TextStyle {
    val generousLineHeight =
        tunedLineHeightSp
            ?: maxOf(lineHeight.value, fontSize.value * 1.6f)
    return copy(
        fontFamily = TeluguFontFamily,
        letterSpacing = 0.sp,
        lineHeight = generousLineHeight.sp,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MannaTypography =
    Typography(
        displayLarge = BaseTypography.displayLarge.teluguDefault(),
        displayMedium = BaseTypography.displayMedium.teluguDefault(),
        displaySmall = BaseTypography.displaySmall.teluguDefault(),
        headlineLarge = BaseTypography.headlineLarge.teluguDefault(),
        headlineMedium = BaseTypography.headlineMedium.teluguDefault(),
        headlineSmall = BaseTypography.headlineSmall.teluguDefault(36f),
        titleLarge = BaseTypography.titleLarge.teluguDefault(36f),
        titleMedium = BaseTypography.titleMedium.teluguDefault(31f),
        titleSmall = BaseTypography.titleSmall.teluguDefault(),
        bodyLarge = BaseTypography.bodyLarge.teluguDefault(31f),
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
        headlineSmallEmphasized = BaseTypography.headlineSmallEmphasized.teluguDefault(36f),
        titleLargeEmphasized = BaseTypography.titleLargeEmphasized.teluguDefault(36f),
        titleMediumEmphasized = BaseTypography.titleMediumEmphasized.teluguDefault(31f),
        titleSmallEmphasized = BaseTypography.titleSmallEmphasized.teluguDefault(),
        bodyLargeEmphasized = BaseTypography.bodyLargeEmphasized.teluguDefault(31f),
        bodyMediumEmphasized = BaseTypography.bodyMediumEmphasized.teluguDefault(),
        bodySmallEmphasized = BaseTypography.bodySmallEmphasized.teluguDefault(),
        labelLargeEmphasized = BaseTypography.labelLargeEmphasized.teluguDefault(),
        labelMediumEmphasized = BaseTypography.labelMediumEmphasized.teluguDefault(),
        labelSmallEmphasized = BaseTypography.labelSmallEmphasized.teluguDefault(),
    )

internal fun TextStyle.teluguVerse(fontSizeSp: Float): TextStyle =
    copy(
        fontFamily = TeluguFontFamily,
        letterSpacing = 0.sp,
        lineHeight =
            (
                fontSizeSp * MannaTypography.bodyLarge.lineHeight.value /
                    MannaTypography.bodyLarge.fontSize.value
            ).sp,
        fontSize = fontSizeSp.sp,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun mannaColorScheme(darkTheme: Boolean): ColorScheme =
    if (darkTheme) {
        darkColorScheme()
    } else {
        expressiveLightColorScheme()
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun mannaWindowBackground(darkTheme: Boolean): Int = mannaColorScheme(darkTheme).surface.toArgb()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = mannaColorScheme(darkTheme),
        motionScheme = MotionScheme.expressive(),
        typography = MannaTypography,
        content = content,
    )
}

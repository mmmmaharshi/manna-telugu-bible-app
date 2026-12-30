package com.example.composedemo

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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private fun notoSansTeluguFont(weight: FontWeight) = Font(
    resId = R.font.noto_sans_telugu,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

internal val TeluguFontFamily = FontFamily(
    notoSansTeluguFont(FontWeight.W400),
    notoSansTeluguFont(FontWeight.W500),
    notoSansTeluguFont(FontWeight.W600),
    notoSansTeluguFont(FontWeight.W700),
)

internal val MannaTypography = Typography(fontFamily = TeluguFontFamily)

internal fun TextStyle.telugu(lineHeight: TextUnit = this.lineHeight): TextStyle = copy(
    fontFamily = TeluguFontFamily,
    letterSpacing = 0.sp,
    lineHeight = lineHeight,
)

internal fun TextStyle.teluguBody(): TextStyle = telugu(lineHeight = 31.sp).copy(fontSize = 16.sp)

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

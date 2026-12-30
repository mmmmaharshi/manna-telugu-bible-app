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

private fun googleSansFont(weight: FontWeight) = Font(
    resId = R.font.google_sans,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

internal val GoogleSansFamily = FontFamily(
    googleSansFont(FontWeight.W400),
    googleSansFont(FontWeight.W500),
    googleSansFont(FontWeight.W600),
    googleSansFont(FontWeight.W700),
)

internal val TeluguFontFamily = FontFamily(Font(R.font.ramaneeyawin))

internal val MannaTypography = Typography(fontFamily = GoogleSansFamily)

internal fun TextStyle.telugu(lineHeight: TextUnit = this.lineHeight): TextStyle = copy(
    fontFamily = TeluguFontFamily,
    fontWeight = FontWeight.W400,
    letterSpacing = 0.sp,
    lineHeight = lineHeight,
)

internal fun TextStyle.teluguBody(): TextStyle = telugu(lineHeight = 38.sp).copy(
    fontSize = 20.sp,
    fontWeight = FontWeight.W500,
)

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

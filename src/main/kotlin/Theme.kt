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

private fun satoshiFont(weight: FontWeight) = Font(
    resId = R.font.satoshi,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

internal val SatoshiFamily = FontFamily(
    satoshiFont(FontWeight.W400),
    satoshiFont(FontWeight.W500),
    satoshiFont(FontWeight.W600),
    satoshiFont(FontWeight.W700),
)

internal val TeluguFontFamily = FontFamily(Font(R.font.ramaneeyawin))

internal val MannaTypography = Typography(fontFamily = SatoshiFamily)

internal fun TextStyle.telugu(): TextStyle = copy(fontFamily = TeluguFontFamily)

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

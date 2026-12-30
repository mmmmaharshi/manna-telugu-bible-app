package com.example.composedemo

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

private fun googleSansFont(weight: FontWeight, variationWeight: Int) = Font(
    resId = R.font.google_sans,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(variationWeight)),
)

internal val GoogleSansFamily = FontFamily(
    googleSansFont(FontWeight.W400, 400),
    googleSansFont(FontWeight.W500, 500),
    googleSansFont(FontWeight.W600, 600),
    googleSansFont(FontWeight.W700, 700),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MannaTypography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = GoogleSansFamily),
        displayMedium = base.displayMedium.copy(fontFamily = GoogleSansFamily),
        displaySmall = base.displaySmall.copy(fontFamily = GoogleSansFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = GoogleSansFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = GoogleSansFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = GoogleSansFamily),
        titleLarge = base.titleLarge.copy(fontFamily = GoogleSansFamily),
        titleMedium = base.titleMedium.copy(fontFamily = GoogleSansFamily),
        titleSmall = base.titleSmall.copy(fontFamily = GoogleSansFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = GoogleSansFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = GoogleSansFamily),
        bodySmall = base.bodySmall.copy(fontFamily = GoogleSansFamily),
        labelLarge = base.labelLarge.copy(fontFamily = GoogleSansFamily),
        labelMedium = base.labelMedium.copy(fontFamily = GoogleSansFamily),
        labelSmall = base.labelSmall.copy(fontFamily = GoogleSansFamily),
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontFamily = GoogleSansFamily),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontFamily = GoogleSansFamily),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontFamily = GoogleSansFamily),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontFamily = GoogleSansFamily),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontFamily = GoogleSansFamily),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontFamily = GoogleSansFamily),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontFamily = GoogleSansFamily),
        titleMediumEmphasized = base.titleMediumEmphasized.copy(fontFamily = GoogleSansFamily),
        titleSmallEmphasized = base.titleSmallEmphasized.copy(fontFamily = GoogleSansFamily),
        bodyLargeEmphasized = base.bodyLargeEmphasized.copy(fontFamily = GoogleSansFamily),
        bodyMediumEmphasized = base.bodyMediumEmphasized.copy(fontFamily = GoogleSansFamily),
        bodySmallEmphasized = base.bodySmallEmphasized.copy(fontFamily = GoogleSansFamily),
        labelLargeEmphasized = base.labelLargeEmphasized.copy(fontFamily = GoogleSansFamily),
        labelMediumEmphasized = base.labelMediumEmphasized.copy(fontFamily = GoogleSansFamily),
        labelSmallEmphasized = base.labelSmallEmphasized.copy(fontFamily = GoogleSansFamily),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MannaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> expressiveLightColorScheme()
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = MannaTypography,
        content = content,
    )
}

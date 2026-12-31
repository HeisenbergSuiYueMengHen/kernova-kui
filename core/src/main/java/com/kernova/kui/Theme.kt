package com.kernova.kui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val day =
    lightColorScheme(
        primary = Color(0xff1553bb),
        onPrimary = Color.White,
        primaryContainer = Color(0xffdfebff),
        onPrimaryContainer = Color(0xff10346a),
        secondaryContainer = Color(0xffdfebff),
        onSecondaryContainer = Color(0xff10346a),
        background = Color(0xfff5f7fb),
        onBackground = Color(0xff141e30),
        surface = Color.White,
        onSurface = Color(0xff151d28),
        surfaceContainer = Color(0xffebf0f7),
        surfaceContainerLow = Color(0xfff3f6fc),
        surfaceContainerHigh = Color(0xffe8eef8),
        surfaceContainerHighest = Color(0xffe5ecf5),
        onSurfaceVariant = Color(0xff55657b),
        outline = Color(0xff717d8f),
        outlineVariant = Color(0xffe3e9f2),
        error = Color(0xffb12233),
    )
private val night =
    darkColorScheme(
        primary = Color(0xffacc9ff),
        onPrimary = Color(0xff082b60),
        primaryContainer = Color(0xff153965),
        onPrimaryContainer = Color(0xffdbe9ff),
        secondaryContainer = Color(0xff153965),
        onSecondaryContainer = Color(0xffdbe9ff),
        background = Color(0xff101419),
        onBackground = Color(0xffe7ecf4),
        surface = Color(0xff1a202a),
        onSurface = Color(0xffe7ecf4),
        surfaceContainer = Color(0xff232b35),
        surfaceContainerLow = Color(0xff1d2632),
        surfaceContainerHigh = Color(0xff283444),
        surfaceContainerHighest = Color(0xff303e50),
        onSurfaceVariant = Color(0xffb9c5d5),
        outline = Color(0xff8996a9),
        outlineVariant = Color(0xff323e4e),
        error = Color(0xffffb3b5),
    )

@Immutable
data class KTokens(val dark: Boolean) {
    val success = if (dark) Color(0xff72dfb1) else Color(0xff006947)
    val warning = if (dark) Color(0xffffbb77) else Color(0xff864600)
    val inset = 20.dp
    val gap = 12.dp
    val panel = RoundedCornerShape(20.dp)
    val control = RoundedCornerShape(14.dp)
}

val LocalK = staticCompositionLocalOf { KTokens(false) }
val colors: ColorScheme
    @Composable get() = MaterialTheme.colorScheme
val tokens: KTokens
    @Composable get() = LocalK.current
val type: Typography
    @Composable get() = MaterialTheme.typography
private val typography =
    Typography(
        headlineMedium =
            TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
        headlineSmall =
            TextStyle(fontSize = 23.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
        titleMedium =
            TextStyle(fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
        titleSmall =
            TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
        labelLarge =
            TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    )

@Composable
fun KTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme =
        if (dynamic && Build.VERSION.SDK_INT >= 31) {
            if (dark) dynamicDarkColorScheme(LocalContext.current)
            else dynamicLightColorScheme(LocalContext.current)
        } else if (dark) night else day
    CompositionLocalProvider(
        LocalK provides KTokens(dark),
        LocalContentColor provides scheme.onSurface,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

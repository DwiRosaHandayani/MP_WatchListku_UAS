package com.example.firebase.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SoftPurpleLight,
    onPrimary = OnDark,
    secondary = SoftPink,
    tertiary = TertiaryPink,

    background = Color(0xFF141218),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E1E5),

    // tombol (biar tetap kelihatan tegas)
    primaryContainer = ButtonPurple,
    onPrimaryContainer = OnLight
)

private val LightColorScheme = lightColorScheme(
    // overall soft
    primary = PrimaryPurple,
    onPrimary = OnDark, // karena primary kamu pastel (terang), teksnya aman gelap

    secondary = SecondaryPink,
    tertiary = TertiaryPink,

    background = SoftPinkLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceDark,

    // tombol & komponen filled biar lebih gelap dan cakep
    primaryContainer = ButtonPurple,
    onPrimaryContainer = OnLight
)

@Composable
fun FirebaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Biar gak ikut wallpaper (yang bikin hijau), default kita matiin
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            // status bar ikut tema
            window.statusBarColor = colorScheme.primary.toArgb()

            // kalau theme terang -> icon status bar gelap (true)
            // kalau theme gelap -> icon status bar terang (false)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

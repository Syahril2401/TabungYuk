package com.tabungyuk.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

val BluePrimary = Color(0xFF76B5F3)
val BlueDark = Color(0xFF17345A)
val BlueContainer = Color(0xFFDCEBFF)
val AmberAccent = Color(0xFFF0B35D)
val BackgroundLight = Color(0xFFF3F7FF)
val SurfaceWhite = Color(0xFFFFFFFF)
val OnSurfaceDark = Color(0xFF17243A)
val TextMuted = Color(0xFF77869A)
val SuccessGreen = Color(0xFF43A889)
val ErrorRed = Color(0xFFE86D72)

// Nama lama dipertahankan agar layar yang belum disentuh tetap memakai warna baru.
val TealPrimary = BluePrimary
val TealDark = BlueDark
val TealContainer = BlueContainer

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = BlueDark,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueDark,
    secondary = AmberAccent,
    background = BackgroundLight,
    onBackground = OnSurfaceDark,
    surface = SurfaceWhite,
    onSurface = OnSurfaceDark,
    surfaceVariant = BlueContainer,
    onSurfaceVariant = TextMuted,
    error = ErrorRed
)

private val TabungYukShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val TabungYukTypography = Typography(
    headlineMedium = TextStyle(fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 33.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun TabungYukTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = TabungYukTypography,
        shapes = TabungYukShapes,
        content = content
    )
}

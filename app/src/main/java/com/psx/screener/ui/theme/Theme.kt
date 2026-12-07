package com.psx.screener.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BgDark = Color(0xFF0B111E)
val SurfaceDark = Color(0xFF0F172A)
val CardBg = Color(0xFF131C2E)
val CardBorder = Color(0xFF23304A)
val Emerald = Color(0xFF10B981)
val EmeraldDim = Color(0xFF064E3B)
val Rose = Color(0xFFEF4444)
val RoseDim = Color(0xFF7F1D1D)
val Amber = Color(0xFFF59E0B)
val SkyBlue = Color(0xFF38BDF8)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val PsxColorScheme = darkColorScheme(
    primary = Emerald,
    onPrimary = Color(0xFF022C22),
    secondary = SkyBlue,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = CardBg,
    onSurfaceVariant = TextSecondary,
    error = Rose,
    outline = CardBorder
)

private val PsxTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        color = TextSecondary
    )
)

@Composable
fun PsxScreenerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PsxColorScheme,
        typography = PsxTypography,
        content = content
    )
}

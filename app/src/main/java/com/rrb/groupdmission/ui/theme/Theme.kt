package com.rrb.groupdmission.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DeepNavyBg = Color(0xFF090F24)
val NavySurface = Color(0xFF131D3B)
val NavySurfaceElevated = Color(0xFF1C2952)
val NavyBorder = Color(0xFF2E4078)

val EmeraldPrimary = Color(0xFF10B981)
val EmeraldDark = Color(0xFF059669)
val EmeraldSoft = Color(0xFF34D399)

val SubtleBlue = Color(0xFF3B82F6)
val SoftBlue = Color(0xFF60A5FA)
val DeepBlue = Color(0xFF1D4ED8)

val IndigoVivid = Color(0xFF6366F1)
val VioletVivid = Color(0xFF8B5CF6)
val TealVivid = Color(0xFF14B8A6)
val CyanVivid = Color(0xFF06B6D4)
val RoseVivid = Color(0xFFF43F5E)
val OrangeVivid = Color(0xFFF97316)
val GoldVivid = Color(0xFFFBBF24)

val AmberWarning = Color(0xFFF59E0B)
val CoralError = Color(0xFFEF4444)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF042218),
    primaryContainer = Color(0xFF0E3F31),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = IndigoVivid,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF232C6B),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = AmberWarning,
    onTertiary = Color(0xFF2A1800),
    background = DeepNavyBg,
    onBackground = Color(0xFFF8FAFC),
    surface = NavySurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = NavyBorder,
    error = CoralError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = Color(0xFFEA580C),
    onTertiary = Color.White,
    background = Color(0xFFF1F5FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8EEFF),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFFC7D2FE),
    error = Color(0xFFE11D48),
    onError = Color.White
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun GroupDMissionTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

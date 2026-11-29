package org.tesis.ie.ceramic.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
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

object CeramicColors {
    val White = Color(0xFFFFFFFF)
    val Cream = Color(0xFFFDFDFB)
    val Surface = Color(0xFFF7F7F7)
    val Text = Color(0xFF171717)
    val SecondaryText = Color(0xFF777777)
    val Divider = Color(0xFFD9D9D9)
    val Accent = Color(0xFFEF3B35)
    val MutedAccent = Color(0xFF927778)
    val DeepAccent = Color(0xFF5C494A)
    val SoftAccent = Color(0xFFF5EEEE)
}

private val CeramicTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 30.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
)

private val CeramicShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun CeramicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = CeramicColors.Accent,
            onPrimary = CeramicColors.White,
            secondary = CeramicColors.MutedAccent,
            onSecondary = CeramicColors.White,
            background = CeramicColors.White,
            onBackground = CeramicColors.Text,
            surface = CeramicColors.White,
            onSurface = CeramicColors.Text,
            surfaceVariant = CeramicColors.Surface,
            outline = CeramicColors.Divider
        ),
        typography = CeramicTypography,
        shapes = CeramicShapes,
        content = content
    )
}

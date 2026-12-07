package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

object MadrasahColors {
    val EmeraldPrimary = Color(0xFF059669)
    val EmeraldDark = Color(0xFF047857)
    val EmeraldDeep = Color(0xFF065F46)
    val EmeraldSoft = Color(0xFFECFDF5)
    val EmeraldContainer = Color(0xFFD1FAE5)
    val SlateBackground = Color(0xFFF8FAFC)
    val CardWhite = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val TextMuted = Color(0xFF64748B)
    val BorderSubtle = Color(0xFFE2E8F0)

    val CallGreen = Color(0xFF059669)
    val CallGreenBg = Color(0xFFECFDF5)
    val WhatsAppGreen = Color(0xFF15803D)
    val WhatsAppBg = Color(0xFFDCFCE7)
    val SmsBlue = Color(0xFF2563EB)
    val SmsBlueBg = Color(0xFFEFF6FF)

    val AbsentRed = Color(0xFFDC2626)
    val AbsentRedBg = Color(0xFFFEF2F2)
    val AbsentRedBorder = Color(0xFFFECACA)

    val AdminAmber = Color(0xFFD97706)
    val AdminAmberBg = Color(0xFFFEF3C7)
}

val HindSiliguriFamily = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal)
)

val NotoSansBengaliFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal)
)

private val MadrasahColorScheme = lightColorScheme(
    primary = MadrasahColors.EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MadrasahColors.EmeraldContainer,
    onPrimaryContainer = MadrasahColors.EmeraldDeep,
    secondary = MadrasahColors.EmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = MadrasahColors.EmeraldSoft,
    onSecondaryContainer = MadrasahColors.EmeraldDeep,
    background = MadrasahColors.SlateBackground,
    onBackground = MadrasahColors.TextPrimary,
    surface = MadrasahColors.CardWhite,
    onSurface = MadrasahColors.TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = MadrasahColors.TextSecondary,
    outline = MadrasahColors.BorderSubtle,
    error = MadrasahColors.AbsentRed,
    onError = Color.White,
    errorContainer = MadrasahColors.AbsentRedBg,
    onErrorContainer = MadrasahColors.AbsentRed
)

val MadrasahTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoSansBengaliFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NotoSansBengaliFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NotoSansBengaliFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = HindSiliguriFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

val MadrasahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MadrasahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MadrasahColorScheme,
        typography = MadrasahTypography,
        shapes = MadrasahShapes,
        content = content
    )
}

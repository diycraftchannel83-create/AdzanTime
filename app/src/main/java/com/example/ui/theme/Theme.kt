package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppThemeOption
import com.example.domain.model.DarkModeOption
import com.example.domain.model.QuranFontOption

@Immutable
data class AppExtendedColors(
    val goldAccent: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val arabicSurface: Color,
    val successTint: Color,
    val subtleBorder: Color
)

val LocalAppColors = staticCompositionLocalOf {
    AppExtendedColors(
        goldAccent = Color(0xFFD4A024),
        heroGradientStart = Color(0xFF0A3E2F),
        heroGradientEnd = Color(0xFF166D52),
        arabicSurface = Color(0xFFF1F7F4),
        successTint = Color(0xFF157A54),
        subtleBorder = Color(0xFFD5E0DA)
    )
}

val LocalQuranFontFamily = staticCompositionLocalOf { QuranMushafFamily }

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun previewSwatchColor(option: AppThemeOption): Color = when (option) {
    AppThemeOption.ZAMRUD_MADINAH -> ZamrudLightPrimary
    AppThemeOption.SENJA_MAKKAH -> SenjaLightPrimary
    AppThemeOption.MALAM_QAMAR -> QamarLightPrimary
    AppThemeOption.FAJAR_NUSANTARA -> FajarLightPrimary
}

fun previewSecondarySwatchColor(option: AppThemeOption): Color = when (option) {
    AppThemeOption.ZAMRUD_MADINAH -> ZamrudLightSecondary
    AppThemeOption.SENJA_MAKKAH -> SenjaLightSecondary
    AppThemeOption.MALAM_QAMAR -> QamarLightSecondary
    AppThemeOption.FAJAR_NUSANTARA -> FajarLightSecondary
}

@Composable
fun NurulAdzanTheme(
    themeOption: AppThemeOption = AppThemeOption.ZAMRUD_MADINAH,
    darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    quranFontOption: QuranFontOption = QuranFontOption.AMIRI_QURAN,
    content: @Composable () -> Unit
) {
    val useDark = when (darkModeOption) {
        DarkModeOption.SYSTEM -> isSystemInDarkTheme()
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
    }

    val colorScheme: ColorScheme = when (themeOption) {
        AppThemeOption.ZAMRUD_MADINAH -> if (useDark) {
            darkColorScheme(
                primary = ZamrudDarkPrimary,
                onPrimary = ZamrudDarkOnPrimary,
                primaryContainer = ZamrudDarkPrimaryContainer,
                onPrimaryContainer = ZamrudDarkOnPrimaryContainer,
                secondary = ZamrudDarkSecondary,
                onSecondary = ZamrudDarkOnSecondary,
                secondaryContainer = ZamrudDarkSecondaryContainer,
                onSecondaryContainer = ZamrudDarkOnSecondaryContainer,
                background = ZamrudDarkBackground,
                surface = ZamrudDarkSurface,
                surfaceVariant = ZamrudDarkSurfaceVariant,
                onBackground = ZamrudDarkOnSurface,
                onSurface = ZamrudDarkOnSurface,
                onSurfaceVariant = ZamrudDarkOnSurfaceVariant
            )
        } else {
            lightColorScheme(
                primary = ZamrudLightPrimary,
                onPrimary = ZamrudLightOnPrimary,
                primaryContainer = ZamrudLightPrimaryContainer,
                onPrimaryContainer = ZamrudLightOnPrimaryContainer,
                secondary = ZamrudLightSecondary,
                onSecondary = ZamrudLightOnSecondary,
                secondaryContainer = ZamrudLightSecondaryContainer,
                onSecondaryContainer = ZamrudLightOnSecondaryContainer,
                background = ZamrudLightBackground,
                surface = ZamrudLightSurface,
                surfaceVariant = ZamrudLightSurfaceVariant,
                onBackground = ZamrudLightOnSurface,
                onSurface = ZamrudLightOnSurface,
                onSurfaceVariant = ZamrudLightOnSurfaceVariant
            )
        }

        AppThemeOption.SENJA_MAKKAH -> if (useDark) {
            darkColorScheme(
                primary = SenjaDarkPrimary,
                onPrimary = SenjaDarkOnPrimary,
                primaryContainer = SenjaDarkPrimaryContainer,
                onPrimaryContainer = SenjaDarkOnPrimaryContainer,
                secondary = SenjaDarkSecondary,
                onSecondary = SenjaDarkOnSecondary,
                secondaryContainer = SenjaDarkSecondaryContainer,
                onSecondaryContainer = SenjaDarkOnSecondaryContainer,
                background = SenjaDarkBackground,
                surface = SenjaDarkSurface,
                surfaceVariant = SenjaDarkSurfaceVariant,
                onBackground = SenjaDarkOnSurface,
                onSurface = SenjaDarkOnSurface,
                onSurfaceVariant = SenjaDarkOnSurfaceVariant
            )
        } else {
            lightColorScheme(
                primary = SenjaLightPrimary,
                onPrimary = SenjaLightOnPrimary,
                primaryContainer = SenjaLightPrimaryContainer,
                onPrimaryContainer = SenjaLightOnPrimaryContainer,
                secondary = SenjaLightSecondary,
                onSecondary = SenjaLightOnSecondary,
                secondaryContainer = SenjaLightSecondaryContainer,
                onSecondaryContainer = SenjaLightOnSecondaryContainer,
                background = SenjaLightBackground,
                surface = SenjaLightSurface,
                surfaceVariant = SenjaLightSurfaceVariant,
                onBackground = SenjaLightOnSurface,
                onSurface = SenjaLightOnSurface,
                onSurfaceVariant = SenjaLightOnSurfaceVariant
            )
        }

        AppThemeOption.MALAM_QAMAR -> if (useDark) {
            darkColorScheme(
                primary = QamarDarkPrimary,
                onPrimary = QamarDarkOnPrimary,
                primaryContainer = QamarDarkPrimaryContainer,
                onPrimaryContainer = QamarDarkOnPrimaryContainer,
                secondary = QamarDarkSecondary,
                onSecondary = QamarDarkOnSecondary,
                secondaryContainer = QamarDarkSecondaryContainer,
                onSecondaryContainer = QamarDarkOnSecondaryContainer,
                background = QamarDarkBackground,
                surface = QamarDarkSurface,
                surfaceVariant = QamarDarkSurfaceVariant,
                onBackground = QamarDarkOnSurface,
                onSurface = QamarDarkOnSurface,
                onSurfaceVariant = QamarDarkOnSurfaceVariant
            )
        } else {
            lightColorScheme(
                primary = QamarLightPrimary,
                onPrimary = QamarLightOnPrimary,
                primaryContainer = QamarLightPrimaryContainer,
                onPrimaryContainer = QamarLightOnPrimaryContainer,
                secondary = QamarLightSecondary,
                onSecondary = QamarLightOnSecondary,
                secondaryContainer = QamarLightSecondaryContainer,
                onSecondaryContainer = QamarLightOnSecondaryContainer,
                background = QamarLightBackground,
                surface = QamarLightSurface,
                surfaceVariant = QamarLightSurfaceVariant,
                onBackground = QamarLightOnSurface,
                onSurface = QamarLightOnSurface,
                onSurfaceVariant = QamarLightOnSurfaceVariant
            )
        }

        AppThemeOption.FAJAR_NUSANTARA -> if (useDark) {
            darkColorScheme(
                primary = FajarDarkPrimary,
                onPrimary = FajarDarkOnPrimary,
                primaryContainer = FajarDarkPrimaryContainer,
                onPrimaryContainer = FajarDarkOnPrimaryContainer,
                secondary = FajarDarkSecondary,
                onSecondary = FajarDarkOnSecondary,
                secondaryContainer = FajarDarkSecondaryContainer,
                onSecondaryContainer = FajarDarkOnSecondaryContainer,
                background = FajarDarkBackground,
                surface = FajarDarkSurface,
                surfaceVariant = FajarDarkSurfaceVariant,
                onBackground = FajarDarkOnSurface,
                onSurface = FajarDarkOnSurface,
                onSurfaceVariant = FajarDarkOnSurfaceVariant
            )
        } else {
            lightColorScheme(
                primary = FajarLightPrimary,
                onPrimary = FajarLightOnPrimary,
                primaryContainer = FajarLightPrimaryContainer,
                onPrimaryContainer = FajarLightOnPrimaryContainer,
                secondary = FajarLightSecondary,
                onSecondary = FajarLightOnSecondary,
                secondaryContainer = FajarLightSecondaryContainer,
                onSecondaryContainer = FajarLightOnSecondaryContainer,
                background = FajarLightBackground,
                surface = FajarLightSurface,
                surfaceVariant = FajarLightSurfaceVariant,
                onBackground = FajarLightOnSurface,
                onSurface = FajarLightOnSurface,
                onSurfaceVariant = FajarLightOnSurfaceVariant
            )
        }
    }

    val extendedColors = when (themeOption) {
        AppThemeOption.ZAMRUD_MADINAH -> AppExtendedColors(
            goldAccent = if (useDark) Color(0xFFF2C464) else Color(0xFFC8921B),
            heroGradientStart = Color(0xFF08382A),
            heroGradientEnd = Color(0xFF15664D),
            arabicSurface = if (useDark) Color(0xFF172721) else Color(0xFFEFF6F2),
            successTint = if (useDark) Color(0xFF69DBA8) else Color(0xFF0E744C),
            subtleBorder = if (useDark) Color(0xFF283B33) else Color(0xFFD7E2DC)
        )
        AppThemeOption.SENJA_MAKKAH -> AppExtendedColors(
            goldAccent = if (useDark) Color(0xFFF5C16C) else Color(0xFFB7791F),
            heroGradientStart = Color(0xFF4A2010),
            heroGradientEnd = Color(0xFF9C4622),
            arabicSurface = if (useDark) Color(0xFF2A1D18) else Color(0xFFFBF2EC),
            successTint = if (useDark) Color(0xFF81D89F) else Color(0xFF2D7A47),
            subtleBorder = if (useDark) Color(0xFF3E2D26) else Color(0xFFEBD9CF)
        )
        AppThemeOption.MALAM_QAMAR -> AppExtendedColors(
            goldAccent = if (useDark) Color(0xFFE0C57E) else Color(0xFF9B7A2C),
            heroGradientStart = Color(0xFF0F1B33),
            heroGradientEnd = Color(0xFF284170),
            arabicSurface = if (useDark) Color(0xFF182236) else Color(0xFFEDF2FA),
            successTint = if (useDark) Color(0xFF7DD8B7) else Color(0xFF1E7B59),
            subtleBorder = if (useDark) Color(0xFF28344E) else Color(0xFFD5DDEC)
        )
        AppThemeOption.FAJAR_NUSANTARA -> AppExtendedColors(
            goldAccent = if (useDark) Color(0xFFF0C66B) else Color(0xFFBF8A1D),
            heroGradientStart = Color(0xFF053C47),
            heroGradientEnd = Color(0xFF0E7385),
            arabicSurface = if (useDark) Color(0xFF15262B) else Color(0xFFECF6F8),
            successTint = if (useDark) Color(0xFF70DBB2) else Color(0xFF117A55),
            subtleBorder = if (useDark) Color(0xFF243A40) else Color(0xFFD0E3E8)
        )
    }

    CompositionLocalProvider(
        LocalAppColors provides extendedColors,
        LocalQuranFontFamily provides quranFontFamily(quranFontOption)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

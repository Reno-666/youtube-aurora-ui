package com.reno666.youtubeaurora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.reno666.youtubeaurora.model.AuroraThemeStyle

object AuroraColors {
    val DeepBg = Color(0xFF090712)
    val MidBg = Color(0xFF0E0A1D)
    val CardBg = Color(0xFF140E24)
    val MiniPlayerBg = Color(0xF2130F22)
    val RailActiveStart = Color(0xEB62369E)
    val RailActiveEnd = Color(0xE03E1F6B)
    val ChipActiveStart = Color(0xFF6D4AFF)
    val ChipActiveMid = Color(0xFF8B5CF6)
    val ChipActiveEnd = Color(0xFFA855F7)
    val LavenderPill = Color(0xFFD8B4FE)
    val LavenderPillText = Color(0xFF1A0F30)
    val YouTubeRed = Color(0xFFFF0033)
    val LiveRed = Color(0xFFE11D48)
    val BadgeRed = Color(0xFFFF1744)
    val GlassBorder = Color(0x1EFFFFFF)
    val GlassSurface = Color(0x10FFFFFF)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB9B1CE)
    val TextMuted = Color(0xFF8D85A6)
    val SparkleLight = Color(0xFFD8B4FE)
    val SparkleAccent = Color(0xFFA78BFA)
}

@Composable
fun YouTubeAuroraTheme(
    themeStyle: AuroraThemeStyle = AuroraThemeStyle.AURORA_PURPLE,
    content: @Composable () -> Unit
) {
    val bg = when (themeStyle) {
        AuroraThemeStyle.OLED_OBSIDIAN -> Color(0xFF030208)
        AuroraThemeStyle.NEON_VIOLET -> Color(0xFF0C071A)
        AuroraThemeStyle.AURORA_PURPLE -> AuroraColors.DeepBg
    }
    val primary = when (themeStyle) {
        AuroraThemeStyle.NEON_VIOLET -> Color(0xFFC084FC)
        else -> AuroraColors.ChipActiveEnd
    }

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        secondary = AuroraColors.LavenderPill,
        onSecondary = AuroraColors.LavenderPillText,
        background = bg,
        onBackground = AuroraColors.TextPrimary,
        surface = AuroraColors.CardBg,
        onSurface = AuroraColors.TextPrimary,
        surfaceVariant = Color(0xFF1B1431),
        onSurfaceVariant = AuroraColors.TextSecondary,
        error = AuroraColors.LiveRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

package com.smartlens.presentation.theme

import androidx.compose.ui.graphics.Color

// Premium Palette - SmartLens Visual Identity
val Graphite = Color(0xFF0C0E10)
val GraphiteSurface = Color(0xFF16181B)
val SoftWhite = Color(0xFFF9FBFB)
val SlateText = Color(0xFF8E9196)
val MutedText = Color(0xFF4A4D54)
val TealAccent = Color(0xFF00BFA5)

// Status Colors
val StatusSafe = Color(0xFF2BCBBA)
val StatusWarning = Color(0xFFFED330)
val StatusRisk = Color(0xFFF18A67)
val StatusCritical = Color(0xFFEB3B5A)

// M3 Color Scheme Mappings
val md_theme_dark_primary = TealAccent
val md_theme_dark_onPrimary = Graphite
val md_theme_dark_primaryContainer = TealAccent.copy(alpha = 0.15f)
val md_theme_dark_onPrimaryContainer = Color.White
val md_theme_dark_background = Graphite
val md_theme_dark_onBackground = Color.White
val md_theme_dark_surface = GraphiteSurface
val md_theme_dark_onSurface = Color.White
val md_theme_dark_surfaceVariant = Color(0xFF1A1D21)
val md_theme_dark_onSurfaceVariant = SlateText
val md_theme_dark_outline = MutedText

val md_theme_light_primary = TealAccent
val md_theme_light_onPrimary = Color.White
val md_theme_light_primaryContainer = TealAccent.copy(alpha = 0.1f)
val md_theme_light_onPrimaryContainer = Graphite
val md_theme_light_background = SoftWhite
val md_theme_light_onBackground = Graphite
val md_theme_light_surface = Color.White
val md_theme_light_onSurface = Graphite
val md_theme_light_surfaceVariant = Color(0xFFEFF3F5)
val md_theme_light_onSurfaceVariant = SlateText
val md_theme_light_outline = Color(0xFFD1D8E0)

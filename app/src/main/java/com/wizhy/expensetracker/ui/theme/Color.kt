package com.wizhy.expensetracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class WizhyColorTokens(
    val backgroundPrimary: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val accentPrimary: Color,
    val accentGlow: Color,
    val incomeMint: Color,
    val expenseCoral: Color,
    val warningAmber: Color,
    val transferCyan: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
)

val WizhyDarkTokens = WizhyColorTokens(
    backgroundPrimary = Color(0xFF0A0D14),
    surfaceCard = Color(0xFF121722),
    surfaceElevated = Color(0xFF1A2130),
    borderSubtle = Color(0xFF242D3F),
    accentPrimary = Color(0xFF2979FF),
    accentGlow = Color(0x2E2979FF),
    incomeMint = Color(0xFF00E676),
    expenseCoral = Color(0xFFFF5252),
    warningAmber = Color(0xFFFFB300),
    transferCyan = Color(0xFF00B0FF),
    textPrimary = Color(0xFFF4F7FC),
    textSecondary = Color(0xFF94A3B8),
    isDark = true,
)

val WizhyLightTokens = WizhyColorTokens(
    backgroundPrimary = Color(0xFFF6F8FC),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEF2F8),
    borderSubtle = Color(0xFFDCE3EE),
    accentPrimary = Color(0xFF1565C0),
    accentGlow = Color(0x1A1565C0),
    incomeMint = Color(0xFF008947),
    expenseCoral = Color(0xFFD32F2F),
    warningAmber = Color(0xFFE65100),
    transferCyan = Color(0xFF0277BD),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    isDark = false,
)

val LocalWizhyColors = staticCompositionLocalOf { WizhyDarkTokens }

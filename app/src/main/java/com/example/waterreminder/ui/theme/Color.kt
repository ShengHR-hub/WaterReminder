package com.example.waterreminder.ui.theme

import androidx.compose.ui.graphics.Color

val WaterBlue = Color(0xFF2196F3)
val WaterLight = Color(0xFFBBDEFB)
val WaterDark = Color(0xFF1565C0)
val SkyBlue = Color(0xFF64B5F6)
val BackgroundLight = Color(0xFFF5F9FF)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF212121)
val TextSecondary = Color(0xFF757575)
val SuccessGreen = Color(0xFF4CAF50)
val WarningOrange = Color(0xFFFF9800)
val ErrorRed = Color(0xFFF44336)

data class ThemePreset(
    val name: String,
    val emoji: String,
    val primary: Color,
    val primaryDark: Color,
    val primaryLight: Color,
    val colorValue: Long
)

val ThemePresets = listOf(
    ThemePreset("水蓝", "💧", Color(0xFF2196F3), Color(0xFF1565C0), Color(0xFFBBDEFB), 0xFF2196F3),
    ThemePreset("樱花粉", "🌸", Color(0xFFE91E63), Color(0xFFAD1457), Color(0xFFF8BBD0), 0xFFE91E63),
    ThemePreset("活力橙", "🍊", Color(0xFFFF9800), Color(0xFFE65100), Color(0xFFFFE0B2), 0xFFFF9800),
    ThemePreset("薄荷绿", "🍃", Color(0xFF4CAF50), Color(0xFF2E7D32), Color(0xFFC8E6C9), 0xFF4CAF50),
    ThemePreset("葡萄紫", "🍇", Color(0xFF9C27B0), Color(0xFF6A1B9A), Color(0xFFE1BEE7), 0xFF9C27B0),
    ThemePreset("深邃蓝", "🌙", Color(0xFF3F51B5), Color(0xFF283593), Color(0xFFC5CAE9), 0xFF3F51B5),
    ThemePreset("珊瑚红", "🪸", Color(0xFFFF5722), Color(0xFFBF360C), Color(0xFFFFCCBC), 0xFFFF5722),
    ThemePreset("青柠绿", "🍋", Color(0xFF8BC34A), Color(0xFF558B2F), Color(0xFFDCEDC8), 0xFF8BC34A),
    ThemePreset("暗夜紫", "🫐", Color(0xFF673AB7), Color(0xFF4527A0), Color(0xFFD1C4E9), 0xFF673AB7),
    ThemePreset("墨绿", "🌿", Color(0xFF009688), Color(0xFF00695C), Color(0xFFB2DFDB), 0xFF009688),
)

package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TradeCategory(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
) {
    ELECTRICIAN(
        id = "electrician",
        titleAr = "كهربائي",
        subtitleAr = "تمديدات، أعطال وإنارة",
        icon = Icons.Rounded.Bolt,
        accentColor = Color(0xFFD97706),
        containerColor = Color(0xFFFEF3C7)
    ),
    PLUMBER(
        id = "plumber",
        titleAr = "سباك",
        subtitleAr = "مواسير، تسربات وصرف",
        icon = Icons.Rounded.Plumbing,
        accentColor = Color(0xFF0284C7),
        containerColor = Color(0xFFE0F2FE)
    ),
    CARPENTER(
        id = "carpenter",
        titleAr = "نجار",
        subtitleAr = "أبواب، أثاث ومطابخ",
        icon = Icons.Rounded.Carpenter,
        accentColor = Color(0xFF9A3412),
        containerColor = Color(0xFFFFEDD5)
    ),
    BLACKSMITH(
        id = "blacksmith",
        titleAr = "حداد",
        subtitleAr = "لحام، بوابات ومظلات",
        icon = Icons.Rounded.Hardware,
        accentColor = Color(0xFF475569),
        containerColor = Color(0xFFE2E8F0)
    ),
    PAINTER(
        id = "painter",
        titleAr = "دهان ونقاش",
        subtitleAr = "دهانات، جبس وديكور",
        icon = Icons.Rounded.FormatPaint,
        accentColor = Color(0xFF7C3AED),
        containerColor = Color(0xFFEDE9FE)
    ),
    MASON(
        id = "mason",
        titleAr = "بناء ومقاول",
        subtitleAr = "ترميم، عظم وتشطيب",
        icon = Icons.Rounded.Construction,
        accentColor = Color(0xFFB45309),
        containerColor = Color(0xFFFEF3C7)
    ),
    HVAC(
        id = "hvac",
        titleAr = "تكييف وتبريد",
        subtitleAr = "تركيب، غسيل وشحن فريون",
        icon = Icons.Rounded.AcUnit,
        accentColor = Color(0xFF0D9488),
        containerColor = Color(0xFFCCFBF1)
    ),
    TILER(
        id = "tiler",
        titleAr = "مبلط ومليس",
        subtitleAr = "سيراميك، رخام ولياسة",
        icon = Icons.Rounded.GridView,
        accentColor = Color(0xFF4F46E5),
        containerColor = Color(0xFFE0E7FF)
    ),
    MECHANIC(
        id = "mechanic",
        titleAr = "ميكانيكي",
        subtitleAr = "صيانة سيارات ومعدات",
        icon = Icons.Rounded.Build,
        accentColor = Color(0xFFBE123C),
        containerColor = Color(0xFFFFE4E6)
    ),
    GENERAL(
        id = "general",
        titleAr = "عامل فزعة",
        subtitleAr = "تحميل، نقل وأعمال عامة",
        icon = Icons.Rounded.Engineering,
        accentColor = Color(0xFF15803D),
        containerColor = Color(0xFFDCFCE7)
    );

    companion object {
        fun fromId(id: String): TradeCategory {
            return entries.firstOrNull { it.id == id } ?: GENERAL
        }
    }
}

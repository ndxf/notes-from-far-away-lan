package com.aakhalid.nfal.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Citrus Dream — Light ─────────────────────────────────────────────────────
//  Palette: blazing orange hero, vivid emerald secondary, warm cream ground.
//  Feels like freshly-cut citrus on a Mediterranean terrace.

object CitrusLight {
    val Primary          = Color(0xFFE8500A)   // deep orange-red — hero
    val OnPrimary        = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFFFDDCC)   // light peach
    val OnPrimaryContainer= Color(0xFF340F00)

    val Secondary        = Color(0xFF057A55)   // rich emerald
    val OnSecondary      = Color(0xFFFFFFFF)
    val SecondaryContainer= Color(0xFFC6F6E0)  // mint
    val OnSecondaryContainer= Color(0xFF002817)

    val Tertiary         = Color(0xFFD97706)   // golden amber
    val OnTertiary       = Color(0xFFFFFFFF)
    val TertiaryContainer= Color(0xFFFEF3C7)   // warm yellow
    val OnTertiaryContainer= Color(0xFF1C0A00)

    val Background       = Color(0xFFFFFCF5)   // warm cream white
    val OnBackground     = Color(0xFF1A0A00)   // deep warm brown

    val Surface          = Color(0xFFFFFFFF)
    val OnSurface        = Color(0xFF1A0A00)
    val SurfaceVariant   = Color(0xFFFFEDD5)   // pale orange
    val OnSurfaceVariant = Color(0xFF7C4018)

    val Outline          = Color(0xFFD9803A)   // warm orange border
    val OutlineVariant   = Color(0xFFF5CDB4)

    val Error            = Color(0xFFDC2626)
    val OnError          = Color(0xFFFFFFFF)

    // Custom — not in M3 spec but used directly in Compose UI
    val AccentGlow       = Color(0x1FE8500A)   // 12% orange
    val CardBorder       = Color(0x1AE8500A)   // 10% orange — subtle card outline
    val FabShadow        = Color(0x66E8500A)   // 40% orange glow under FAB
    val OfflineBg        = Color(0xFFFEF3C7)
    val OfflineText      = Color(0xFF92400E)
}

// ─── Void Elegance — Dark ─────────────────────────────────────────────────────
//  Palette: electric cyan hero, vivid violet secondary, hot-rose tertiary.
//  Feels like a cyberpunk skyline viewed from orbit.

object VoidDark {
    val Primary          = Color(0xFF06B6D4)   // vivid cyan
    val OnPrimary        = Color(0xFF001721)
    val PrimaryContainer = Color(0xFF004E61)
    val OnPrimaryContainer= Color(0xFFB8EFFE)

    val Secondary        = Color(0xFFA855F7)   // vivid purple
    val OnSecondary      = Color(0xFF2D0057)
    val SecondaryContainer= Color(0xFF530096)
    val OnSecondaryContainer= Color(0xFFEEDCFF)

    val Tertiary         = Color(0xFFF43F5E)   // hot rose
    val OnTertiary       = Color(0xFF3D0017)
    val TertiaryContainer= Color(0xFF64002B)
    val OnTertiaryContainer= Color(0xFFFFD9E2)

    val Background       = Color(0xFF050509)   // near-black, slight blue tint
    val OnBackground     = Color(0xFFE2E8F0)

    val Surface          = Color(0xFF0F1017)   // dark blue-grey
    val OnSurface        = Color(0xFFE2E8F0)
    val SurfaceVariant   = Color(0xFF1A1B28)   // slightly lighter
    val OnSurfaceVariant = Color(0xFF8B93B0)

    val Outline          = Color(0xFF2E3352)   // subtle blue-purple border
    val OutlineVariant   = Color(0xFF1E2338)

    val Error            = Color(0xFFFF5370)
    val OnError          = Color(0xFF3E0011)

    // Custom
    val AccentGlow       = Color(0x1F06B6D4)   // 12% cyan
    val CardBorder       = Color(0x1406B6D4)   // 8% cyan card outline
    val FabShadow        = Color(0x6606B6D4)   // 40% cyan FAB glow
    val OfflineBg        = Color(0xFF1A1200)
    val OfflineText      = Color(0xFFFCD34D)
}

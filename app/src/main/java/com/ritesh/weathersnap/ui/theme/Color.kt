package com.ritesh.weathersnap.ui.theme

import androidx.compose.ui.graphics.Color

val SunAmber = Color(0xFFFFB84D)
val SunAmberSoft = Color(0xFFFFD58A)
val SkyBlue = Color(0xFF9DD5F5)
val FieldGreen = Color(0xFF8CB58B)

val NightInk = Color(0xFF08131C)
val StormSurface = Color(0xFF111E28)
val StormSurfaceHigh = Color(0xFF1B2B36)
val CloudOutline = Color(0xFF3A4A55)

val FrostWhite = Color(0xFFF7FAFC)
val MistWhite = Color(0xFFDCE6EC)
val OnPhoto = Color.White
val OnPhotoMuted = Color.White.copy(alpha = 0.78f)

// Compatibility aliases for the legacy components that are no longer used by
// the primary screens but remain useful to previews and incremental work.
val Lime = SunAmber
val LimeSoft = SunAmberSoft
val MintSoft = MistWhite
val DeepGreen = NightInk
val ForestGreen = StormSurface
val SurfaceDark = NightInk
val SurfaceCard = StormSurface
val SurfaceCardSoft = StormSurfaceHigh
val OutlineSubtle = CloudOutline
val OnSurface = FrostWhite
val OnSurfaceMuted = MistWhite.copy(alpha = 0.74f)
val ChipTeal = Color(0xFF183A3B)
val ChipTealText = Color(0xFF9DDCCF)
val ChipBlue = Color(0xFF18324A)
val ChipBlueText = SkyBlue
val ChipAmber = Color(0xFF49371E)
val ChipAmberText = SunAmberSoft

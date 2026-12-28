package com.ziadev.selis.core.design.theme

import androidx.compose.ui.graphics.Color

// Dark theme tokens (exact Selis palette)
internal val SignalYellow = Color(0xFFFFD400)
internal val AppBlack = Color(0xFF101010)
internal val SurfaceLowDark = Color(0xFF171717)
internal val InkDark = Color(0xFFF2F2F0)
internal val InkMutedDark = Color(0xFFA8A8A2)
internal val OutlineDark = Color(0xFF2A2A2A)
internal val ErrorDark = Color(0xFFFF6B6B)
internal val OnErrorDark = Color(0xFF101010)
internal val OverlayDark = Color(0xFF000000)

// Light theme tokens (exact Selis palette)
internal val OchreDark = Color(0xFFA87C00)
internal val PureWhite = Color(0xFFFFFFFF)
internal val BackgroundLight = Color(0xFFF7F7F5)
internal val InkLight = Color(0xFF171717)
internal val InkMutedLight = Color(0xFF5A5A55)
internal val OutlineLight = Color(0xFFDCDCD8)
internal val ErrorLight = Color(0xFFB3261E)
internal val OnErrorLight = Color(0xFFFFFFFF)

// Export/imaging neutral color tokens referenced via helper so no other file hardcodes hex colors
object SelisCanvasColors {
    val PaperWhite: Color = PureWhite
    val MaskEraseWhite: Color = PureWhite
    val MaskKeepBlack: Color = OverlayDark
    val ScrimBlack: Color = OverlayDark
    val DarkOverlayInk: Color = PureWhite
}

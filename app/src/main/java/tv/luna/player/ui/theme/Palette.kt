package tv.luna.player.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The brand colours used across the app, for the current [season] (everyday blue, Christmas red, or New Year gold). Plain
 * getters, so drawing code can read them anywhere; they read [season], so whatever used them redraws when the day changes it.
 */
object Palette {
    var season by mutableStateOf(Season.today())

    private fun pick(normal: Long, christmas: Long, newYear: Long) =
        Color(when (season) { Season.NORMAL -> normal; Season.CHRISTMAS -> christmas; Season.NEW_YEAR -> newYear })

    /** Bright highlight: progress bars, LIVE badge, small labels. */
    val accent: Color get() = pick(0xFF5CB8FF, 0xFFFFE2A6, 0xFFFFD66B)
    /** Dark text on a white (focused) control. */
    val ink: Color get() = pick(0xFF06143D, 0xFF4A0D16, 0xFF2A1D00)
    val inkMid: Color get() = pick(0xFF0F3A9E, 0xFF8C1A2A, 0xFF7A5A10)
    /** The strong brand colour (switches turned on, cover fallbacks). */
    val bright: Color get() = pick(0xFF1F7BFF, 0xFFC8384A, 0xFFE0B030)
    /** Soft glow around focused cells. */
    val glow: Color get() = pick(0xFFBFE0FF, 0xFFFFD9D4, 0xFFFFE9A8)
    /** The moon on the background. */
    val moon: Color get() = pick(0xFF8CC8FF, 0xFFFFC9C2, 0xFFFFD98A)
    /** The top menu's glass and its edge. */
    val navGlass: Color get() = pick(0xA6061A4D, 0xA64A0D16, 0xA6201A08)
    val navBorder: Color get() = pick(0x525CB8FF, 0x52FFE2A6, 0x52FFD66B)
    val selected: Color get() = pick(0x385CB8FF, 0x38FFE2A6, 0x38FFD66B)
    /** The panel menus and dropdowns sit on (top, bottom, edge). */
    val panelTop: Color get() = pick(0xFA1E3FAB, 0xFA7A1424, 0xFA3A2D0E)
    val panelBottom: Color get() = pick(0xFA16308F, 0xFA55101D, 0xFA241A08)
    val panelEdge: Color get() = pick(0x59A9C1FF, 0x59FFD0C8, 0x59FFD66B)
}

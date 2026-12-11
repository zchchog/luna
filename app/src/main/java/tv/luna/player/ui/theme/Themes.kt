package tv.luna.player.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The app's colours (spec §6A.2). bg = background gradient stops; vod* = Movies/Series screens. */
data class ThemeColors(
    val bg: List<Color>, val panel: Color, val cell: Color, val cellDim: Color, val focus: Color, val onFocus: Color,
    val accent: Color, val text: Color, val muted: Color, val vodBg: Color, val vodCard: Color,
)

/** The colours for [season]: the everyday sky blue, Christmas red, or New Year gold (derived the same way for each). */
fun colorsFor(season: Season): ThemeColors = when (season) {
    Season.NORMAL -> ThemeColors(
        bg = listOf(Color(0xFF030B2E), Color(0xFF0A2C86), Color(0xFF1F63E0)),
        panel = Color(0xF0020822), cell = Color(0x8C3170E2), cellDim = Color(0x591F63E0),
        focus = Color(0xFFEEF3FF), onFocus = Color(0xFF030B2E), accent = Color(0xFF5CB8FF),
        text = Color.White, muted = Color(0x9EFFFFFF), vodBg = Color(0xFF030A29), vodCard = Color(0xFF05174D),
    )
    Season.CHRISTMAS -> ThemeColors(
        bg = listOf(Color(0xFF3A0710), Color(0xFF7A1424), Color(0xFFA82A3A)),
        panel = Color(0xF02B050C), cell = Color(0x8CAF3B4A), cellDim = Color(0x59A82A3A),
        focus = Color(0xFFFFF4F2), onFocus = Color(0xFF3A0710), accent = Color(0xFFFFE2A6),
        text = Color.White, muted = Color(0x9EFFFFFF), vodBg = Color(0xFF34060E), vodCard = Color(0xFF500C17),
    )
    Season.NEW_YEAR -> ThemeColors(
        bg = listOf(Color(0xFF0B0A12), Color(0xFF2E2410), Color(0xFF9A7418)),
        panel = Color(0xF008070D), cell = Color(0x8CA27F2A), cellDim = Color(0x599A7418),
        focus = Color(0xFFFFF6DC), onFocus = Color(0xFF0B0A12), accent = Color(0xFFFFD66B),
        text = Color.White, muted = Color(0x9EFFFFFF), vodBg = Color(0xFF0A0910), vodCard = Color(0xFF171311),
    )
}

/** The everyday look: used where no season is chosen (previews, tests). */
val AppColors = colorsFor(Season.NORMAL)

data class Theme(val colors: ThemeColors)

val LocalTheme = staticCompositionLocalOf { Theme(AppColors) }

/** Inter, one variable font file at the weights the app uses. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Inter = androidx.compose.ui.text.font.FontFamily(listOf(400, 500, 600, 700, 800).map { w ->
    androidx.compose.ui.text.font.Font(tv.luna.player.R.font.inter, androidx.compose.ui.text.font.FontWeight(w),
        variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(w)))
})

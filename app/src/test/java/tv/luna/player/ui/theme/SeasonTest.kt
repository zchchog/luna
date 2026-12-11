package tv.luna.player.ui.theme

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonTest {
    private fun on(m: Int, d: Int) = Season.on(LocalDate.of(2026, m, d))

    @Test fun christmasRunsFirstToThirtiethOfDecember() {
        assertEquals(Season.CHRISTMAS, on(12, 1)); assertEquals(Season.CHRISTMAS, on(12, 25)); assertEquals(Season.CHRISTMAS, on(12, 30))
    }
    @Test fun newYearIsThirtyFirstAndFirst() {
        assertEquals(Season.NEW_YEAR, on(12, 31)); assertEquals(Season.NEW_YEAR, LocalDate.of(2027, 1, 1).let { Season.on(it) })
    }
    @Test fun otherDaysAreEveryday() {
        assertEquals(Season.NORMAL, on(11, 30)); assertEquals(Season.NORMAL, LocalDate.of(2027, 1, 2).let { Season.on(it) })
        assertEquals(Season.NORMAL, on(6, 15))
    }
}

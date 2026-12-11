package tv.luna.player.ui.theme

import java.time.LocalDate
import java.time.Month

/**
 * The look the app wears, chosen by the date alone (nobody picks it): Christmas from 1 to 30 December, New Year on 31 December
 * and 1 January, and the everyday blue the rest of the year.
 */
enum class Season {
    NORMAL, CHRISTMAS, NEW_YEAR;

    companion object {
        /** Set only by a test build, so each look can be seen on any day. */
        var forced: Season? = null

        fun on(date: LocalDate): Season = when {
            date.month == Month.DECEMBER && date.dayOfMonth <= 30 -> CHRISTMAS
            date.month == Month.DECEMBER || date.month == Month.JANUARY && date.dayOfMonth == 1 -> NEW_YEAR
            else -> NORMAL
        }

        fun today(): Season = forced ?: on(LocalDate.now())
    }
}

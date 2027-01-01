package dev.opensanskriti.data

import java.time.LocalDate

/**
 * Festival and vrat dates, worked out from the rules in data/lists/festivals.json for New Delhi.
 * A festival belongs to the day on which its tithi is running at the named moment (sunrise, noon, moonrise and so on).
 * Printed almanacs add regional and sectarian rules, so a date here can be a day away from theirs.
 */
object Almanac {
    enum class Type { TITHI, SOLAR, WEEKDAY_IN_MONTH, FRIDAY_BEFORE_PURNIMA, NONE }
    /** [month] 0 Chaitra to 11 Phalgun, purnimant. [tithi] 1 to 30. [sign] the sun's rashi, 0 Mesh to 11 Meen. [weekday] 1 Monday to 7 Sunday. */
    class Rule(val type: Type, val month: Int = 0, val tithi: Int = 0, val at: String = "sunrise", val plusDays: Long = 0, val sign: Int = 0, val weekday: Int = 1)
    enum class Vrat(val tithis: Set<Int>, val at: String) {
        EKADASHI(setOf(11, 26), "sunrise"), PURNIMA(setOf(15), "sunrise"), AMAVASYA(setOf(30), "sunrise"), PRADOSH(setOf(13, 28), "sunset"), SANKASHTI(setOf(19), "moonrise")
    }

    private fun span(from: LocalDate, to: LocalDate) = generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }
    private fun before(tithi: Int) = (tithi + 28) % 30 + 1
    private fun after(tithi: Int) = tithi % 30 + 1
    private fun apart(a: Int, b: Int) = Math.abs((a - b + 45) % 30 - 15)

    /** every day of a monthly vrat. A tithi that is over before the moment comes round again is kept on the day it runs in. */
    fun days(v: Vrat, from: LocalDate, to: LocalDate): List<LocalDate> = span(from, to).filter { d -> v.tithis.any { falls(d, it, v.at) } }.toList()

    private fun falls(d: LocalDate, tithi: Int, at: String): Boolean {
        if (apart(Panchang.of(d).tithi, tithi) > 2) return false
        val now = Panchang.tithi(Panchang.moment(d, at))
        if (now == tithi) return Panchang.tithi(Panchang.moment(d.minusDays(1), at)) != tithi
        return now == before(tithi) && Panchang.tithi(Panchang.moment(d.plusDays(1), at)) == after(tithi)
    }

    fun days(r: Rule, from: LocalDate, to: LocalDate): List<LocalDate> = when (r.type) {
        Type.NONE -> emptyList()
        Type.TITHI -> span(from.minusDays(r.plusDays), to.minusDays(r.plusDays)).filter { festival(it, r.month, r.tithi, r.at) }.map { it.plusDays(r.plusDays) }.toList()
        // the sun changes sign between this sunrise and the next. After sunset, the festival moves to the next day
        Type.SOLAR -> span(from, to).filter { d -> enters(d, r.sign) && Panchang.rashi(Panchang.sunset(d)) == r.sign || enters(d.minusDays(1), r.sign) && Panchang.rashi(Panchang.sunset(d.minusDays(1))) != r.sign }.toList()
        Type.WEEKDAY_IN_MONTH -> span(from, to).filter { d -> d.dayOfWeek.value == r.weekday && Panchang.of(d).let { it.month == r.month && !it.adhik } }.toList()
        Type.FRIDAY_BEFORE_PURNIMA -> span(from, to).filter { d -> d.dayOfWeek.value == 5 && (0L..6L).any { festival(d.plusDays(it), r.month, 15, "sunrise") } }.toList()
    }
    private fun enters(d: LocalDate, sign: Int) = Panchang.rashi(Panchang.sunrise(d)) != sign && Panchang.rashi(Panchang.sunrise(d.plusDays(1))) == sign
    /** the right tithi in the right month. The extra (adhik) month has no festivals of its own. */
    private fun festival(d: LocalDate, month: Int, tithi: Int, at: String): Boolean {
        val near = Panchang.of(d); if (apart(near.tithi, tithi) > 2) return false
        if (!falls(d, tithi, at)) return false
        // the month of the tithi itself: this morning's, or the next one when a new month starts today
        val day = listOf(near, Panchang.of(d.plusDays(1)), Panchang.of(d.minusDays(1))).minBy { apart(it.tithi, tithi) * 2 + if (it.date == d) 0 else 1 }
        if (day.tithi == tithi) return day.month == month && !day.adhik
        val m = Panchang.monthAt(Panchang.during(d, tithi)); return m.first == month && !m.second
    }
}

package dev.opensanskriti
import dev.opensanskriti.data.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class CoreTest {
    @Test fun roman() {
        assertEquals("Jay hanumaan gyaan gun saagar", Translit.line("जय हनुमान ज्ञान गुन सागर", false))
        assertEquals("Raghupati keenhi bahut badaai", Translit.line("रघुपति कीन्ही बहुत बड़ाई।", false, true))
        assertEquals("Om namah shivaaya", Translit.line("ॐ नमः शिवाय", true))
    }
    @Test fun searchKeys() {
        for (g in listOf(listOf("हनुमान चालीसा", "hanuman chalisa", "Hanumaan Chaleesa", "hanuman chalisaa"), listOf("शिव तांडव", "shiv tandav", "Shiva Tandava", "siv tandav")))
            assertEquals(g.toString(), 1, g.map { Translit.key(it) }.toSet().size)
    }
    @Test fun knownDays() {
        fun d(s: String) = Panchang.of(LocalDate.parse(s))
        assertEquals(1, d("2026-03-19").let { if (it.tithi == 30) 1 else it.tithi }) // Ugadi / Navratri day
        assertEquals(15, d("2026-08-28").tithi); assertEquals(4, d("2026-08-28").month) // Raksha Bandhan, Shravan Purnima
        assertTrue(d("2026-05-25").adhik) // Adhik Jyeshtha 2026
    }
    /** well-known dates for New Delhi */
    @Test fun festivals() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); Library.load(c)
        for ((id, days) in mapOf("diwali" to "2026-11-08 2027-10-29 2028-10-17 2029-11-05", "holi" to "2027-03-22 2028-03-11 2029-03-01", "mahashivratri" to "2027-03-06 2028-02-23", "ram-navami" to "2027-04-15 2028-04-03", "janmashtami" to "2027-08-25 2028-08-13",
            "ganesh-chaturthi" to "2027-09-04 2028-08-23", "sharad-navratri" to "2027-09-30 2028-09-19", "dussehra" to "2027-10-09 2028-09-27", "raksha-bandhan" to "2027-08-17 2028-08-05", "karwa-chauth" to "2027-10-18 2028-10-07", "chhath-puja" to "2027-11-04 2028-10-23", "makar-sankranti" to "2027-01-15 2028-01-15 2029-01-14", "baisakhi" to "2027-04-14"))
            for (d in days.split(' ').map(LocalDate::parse)) { val f = Library.festivals.first { it.id == id }; assertEquals(id, listOf(d), Almanac.days(f.rule, d.withDayOfYear(1), LocalDate.of(d.year, 12, 31))) }
    }
    /** every festival comes once a year, for twenty years, with the extra months in between */
    @Test fun yearAfterYear() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); Library.load(c)
        for (f in Library.festivals) { if (f.rule.type == Almanac.Type.NONE) continue
            for (y in 2026..2045) { val n = Almanac.days(f.rule, LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31)).size
                if (f.rule.type == Almanac.Type.WEEKDAY_IN_MONTH) assertTrue("${f.id} $y $n", n in 4..5) else assertEquals("${f.id} $y", 1, n) } }
    }
    @Test fun vrats() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); Library.load(c)
        for (from in listOf("2027-01-01", "2029-02-20", "2041-06-15").map(LocalDate::parse)) { Library.plan(from)
            for ((k, n) in listOf("ekadashi" to 24..28, "pradosh" to 24..28, "purnima" to 12..14, "amavasya" to 12..14, "sankashti" to 12..14)) assertTrue("$k $from", Library.vrats.count { it.kind == k } in n)
            assertTrue(Library.vrats.filter { it.kind == "ekadashi" }.all { it.katha.isNotEmpty() && Library.get(it.katha) != null }) }
        // the extra month of 2029 has its own two ekadashis
        Library.plan(LocalDate.parse("2029-02-20"))
        for ((d, k) in listOf("2029-03-26" to "ekadashi-padmini-katha", "2029-04-09" to "ekadashi-parama-katha")) { val v = Library.vrats.first { it.kind == "ekadashi" && it.date == LocalDate.parse(d) }; assertEquals(k, v.katha); assertEquals("अधिक चैत्र", v.month) }
    }
    /** no button leads to a text that is not there */
    @Test fun everyLinkOpens() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); Library.load(c)
        assertTrue(Library.texts.size > 500)
        for (x in Library.texts) { val s = Library.sections(c, x.id); assertTrue(x.id, s.isNotEmpty()); for (l in s.flatMap { it.links }) assertNotNull("${x.id} -> $l", Library.get(l)) }
        for (g in dev.opensanskriti.ui.MAIN_GODS) assertTrue(g, Library.of(g).isNotEmpty())
        for (i in 0L..6L) assertTrue(Today(LocalDate.of(2027, 1, 3).plusDays(i)).quick.isNotEmpty())
    }
    @Test fun noInternet() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); val p = c.packageManager.getPackageInfo(c.packageName, android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertFalse(android.Manifest.permission.INTERNET in p)
    }
    /** alarms are set again after a restart, and an intent nobody knows does nothing */
    @Test fun reminders() {
        val c = org.robolectric.RuntimeEnvironment.getApplication(); val alarms = org.robolectric.Shadows.shadowOf(c.getSystemService(android.app.AlarmManager::class.java))
        fun send(action: String) { c.sendBroadcast(android.content.Intent(c, RemindReceiver::class.java).setAction(action)); org.robolectric.shadows.ShadowLooper.idleMainLooper(); var n = 0; while (alarms.scheduledAlarms.isEmpty() && n++ < 20) Thread.sleep(50) }
        send("someone.else.ANYTHING"); assertTrue(alarms.scheduledAlarms.isEmpty())
        send(android.content.Intent.ACTION_BOOT_COMPLETED); assertFalse(alarms.scheduledAlarms.isEmpty())
    }
}

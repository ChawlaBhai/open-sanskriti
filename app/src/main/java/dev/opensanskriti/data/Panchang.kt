package dev.opensanskriti.data

import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.*

/** The Hindu calendar, worked out on the phone. Drik (true positions), Lahiri ayanamsa, sunrise at New Delhi. */
object Panchang {
    class Day(val date: LocalDate, /** 1..30, 1..15 shukla, 16..30 krishna */ val tithi: Int, /** 0 Chaitra.. 11 Phalgun, purnimant (North India) */ val month: Int, val adhik: Boolean) {
        val shukla get() = tithi <= 15
        val inPaksha get() = if (tithi <= 15) tithi else tithi - 15
    }

    val TITHI = listOf("प्रतिपदा","द्वितीया","तृतीया","चतुर्थी","पंचमी","षष्ठी","सप्तमी","अष्टमी","नवमी","दशमी","एकादशी","द्वादशी","त्रयोदशी","चतुर्दशी")
    val TITHI_EN = listOf("Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami","Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi")
    val MONTH = listOf("चैत्र","वैशाख","ज्येष्ठ","आषाढ़","श्रावण","भाद्रपद","आश्विन","कार्तिक","मार्गशीर्ष","पौष","माघ","फाल्गुन")
    val MONTH_EN = listOf("Chaitra","Vaishakh","Jyeshtha","Ashadh","Shravan","Bhadrapad","Ashwin","Kartik","Margashirsha","Paush","Magh","Phalgun")

    private const val LAT = 28.6139; private const val LON = 77.2090
    private fun rad(d: Double) = Math.toRadians(d)
    private fun norm(d: Double) = ((d % 360) + 360) % 360
    private fun jd(d: LocalDate) = d.atStartOfDay().toEpochSecond(ZoneOffset.UTC) / 86400.0 + 2440587.5
    /** UT to dynamical time, about 70 s these years */
    private fun century(jd: Double) = (jd + 70.0 / 86400 - 2451545.0) / 36525

    fun sun(jd: Double): Double {
        val t = century(jd); val m = rad(357.52911 + 35999.05029 * t - .0001537 * t * t)
        val c = (1.914602 - .004817 * t) * sin(m) + (.019993 - .000101 * t) * sin(2 * m) + .000289 * sin(3 * m)
        return norm(280.46646 + 36000.76983 * t + .0003032 * t * t + c - .00569)
    }
    // D, M, M', F, coefficient (1e-6 degrees): the largest terms of Meeus table 47.A
    private val MOON = arrayOf(
        intArrayOf(0,0,1,0,6288774), intArrayOf(2,0,-1,0,1274027), intArrayOf(2,0,0,0,658314), intArrayOf(0,0,2,0,213618), intArrayOf(0,1,0,0,-185116),
        intArrayOf(0,0,0,2,-114332), intArrayOf(2,0,-2,0,58793), intArrayOf(2,-1,-1,0,57066), intArrayOf(2,0,1,0,53322), intArrayOf(2,-1,0,0,45758),
        intArrayOf(0,1,-1,0,-40923), intArrayOf(1,0,0,0,-34720), intArrayOf(0,1,1,0,-30383), intArrayOf(2,0,0,-2,15327), intArrayOf(0,0,1,2,-12528),
        intArrayOf(0,0,1,-2,10980), intArrayOf(4,0,-1,0,10675), intArrayOf(0,0,3,0,10034), intArrayOf(4,0,-2,0,8548), intArrayOf(2,1,-1,0,-7888),
        intArrayOf(2,1,0,0,-6766), intArrayOf(1,0,-1,0,-5163), intArrayOf(1,1,0,0,4987), intArrayOf(2,-1,1,0,4036), intArrayOf(2,0,2,0,3994),
        intArrayOf(4,0,0,0,3861), intArrayOf(2,0,-3,0,3665), intArrayOf(0,1,-2,0,-2689), intArrayOf(2,0,-1,2,-2602), intArrayOf(2,-1,-2,0,2390),
        intArrayOf(1,0,1,0,-2348), intArrayOf(2,-2,0,0,2236), intArrayOf(0,1,2,0,-2120), intArrayOf(0,2,0,0,-2069), intArrayOf(2,-2,-1,0,2048),
        intArrayOf(2,0,1,-2,-1773), intArrayOf(2,0,0,2,-1595), intArrayOf(4,-1,-1,0,1215), intArrayOf(0,0,2,2,-1110), intArrayOf(3,0,-1,0,-892))
    fun moon(jd: Double): Double {
        val t = century(jd)
        val l = 218.3164477 + 481267.88123421 * t - .0015786 * t * t
        val d = 297.8501921 + 445267.1114034 * t - .0018819 * t * t; val m = 357.5291092 + 35999.0502909 * t
        val mp = 134.9633964 + 477198.8675055 * t + .0087414 * t * t; val f = 93.272095 + 483202.0175233 * t - .0036539 * t * t
        val e = 1 - .002516 * t; var s = 0.0
        for (k in MOON) s += k[4] * sin(rad(k[0] * d + k[1] * m + k[2] * mp + k[3] * f)) * (if (abs(k[1]) == 1) e else if (abs(k[1]) == 2) e * e else 1.0)
        s += 3958 * sin(rad(119.75 + 131.849 * t)) + 1962 * sin(rad(l - f)) + 318 * sin(rad(53.09 + 479264.29 * t))
        return norm(l + s / 1e6)
    }
    private fun ayanamsa(jd: Double) = 23.85309 + 1.396971 * century(jd)
    /** Moon ahead of Sun, 0..360 */
    fun phase(jd: Double) = norm(moon(jd) - sun(jd))

    /** the moon's height above the ecliptic, degrees: the largest terms */
    private fun moonLatitude(jd: Double): Double {
        val t = century(jd); val d = 297.8501921 + 445267.1114034 * t; val mp = 134.9633964 + 477198.8675055 * t; val f = 93.272095 + 483202.0175233 * t
        return 5.128122 * sin(rad(f)) + .280602 * sin(rad(mp + f)) + .277693 * sin(rad(mp - f)) + .173237 * sin(rad(2 * d - f)) + .055413 * sin(rad(2 * d - mp + f)) + .046271 * sin(rad(2 * d - mp - f))
    }

    /** When a body at ecliptic [lon], [lat] crosses [height] degrees at Delhi, close to the time [near] */
    private fun crossing(near: Double, rising: Boolean, height: Double, speed: Double, rounds: Int, lon: (Double) -> Double, lat: (Double) -> Double): Double {
        var t = near
        repeat(rounds) {
            val l = rad(lon(t)); val b = rad(lat(t)); val eps = rad(23.4393 - .013 * century(t))
            val dec = asin(sin(b) * cos(eps) + cos(b) * sin(eps) * sin(l)); val ra = norm(Math.toDegrees(atan2(sin(l) * cos(eps) - tan(b) * sin(eps), cos(l))))
            val h = Math.toDegrees(acos((sin(rad(height)) - sin(rad(LAT)) * sin(dec)) / (cos(rad(LAT)) * cos(dec))))
            val ha = norm(280.46061837 + 360.98564736629 * (t - 2451545.0) + LON - ra)
            t += (norm((if (rising) -h else h) - ha + 180) - 180) / speed
        }
        return t
    }
    private val rises = HashMap<LocalDate, Double>(); private val sets = HashMap<LocalDate, Double>()
    /** Sunrise at Delhi as a UT Julian day */
    @Synchronized fun sunrise(date: LocalDate): Double = rises.getOrPut(date) { crossing(jd(date) + .02, true, -.833, 360.98564736629, 3, ::sun) { 0.0 } }
    @Synchronized fun sunset(date: LocalDate): Double = sets.getOrPut(date) { crossing(jd(date) + .54, false, -.833, 360.98564736629, 3, ::sun) { 0.0 } }
    /** the first moonrise after midnight, Indian time */
    fun moonrise(date: LocalDate): Double {
        val midnight = jd(date) - 5.5 / 24; val near = crossing(jd(date) + .5, true, .125, 347.8, 6, ::moon, ::moonLatitude)
        if (near < midnight) return crossing(jd(date) + 1.5, true, .125, 347.8, 6, ::moon, ::moonLatitude)
        if (near >= midnight + 1) return crossing(jd(date) - .5, true, .125, 347.8, 6, ::moon, ::moonLatitude).takeIf { it >= midnight } ?: near
        return near
    }
    /** the moments that festival rules speak of */
    fun moment(d: LocalDate, at: String): Double {
        if (at == "moonrise") return moonrise(d)
        val r = sunrise(d); if (at == "sunrise") return r; if (at == "dawn") return r - .05
        val s = sunset(d)
        return when (at) { "forenoon" -> r + (s - r) * .35; "noon" -> (r + s) / 2; "aparahna" -> r + (s - r) * .7; "sunset" -> s; "dusk" -> s + .03; "midnight" -> (s + sunrise(d.plusDays(1))) / 2; else -> error("unknown moment $at") }
    }
    fun tithi(jd: Double) = (phase(jd) / 12).toInt() + 1
    /** a moment inside a short [tithi] that begins on this day */
    fun during(d: LocalDate, tithi: Int): Double { var t = sunrise(d) + .5; repeat(5) { t -= (norm(phase(t) - (tithi - .5) * 12 + 180) - 180) / 12.190749 }; return t }

    /** the new moon before (dir -1) or after (dir 1) t */
    private fun newMoon(t: Double, dir: Int): Double {
        val p = phase(t); var x = if (dir < 0) t - p / 12.190749 else t + (360 - p) / 12.190749
        repeat(6) { var q = phase(x); if (q > 180) q -= 360; x -= q / 12.190749 }
        return x
    }
    /** the sun's sign, 0 Mesh to 11 Meen */
    fun rashi(jd: Double) = (norm(sun(jd) - ayanamsa(jd)) / 30).toInt()

    /** the purnimant month at a moment, and whether it is an extra (adhik) one */
    fun monthAt(jd: Double): Pair<Int, Boolean> {
        val ra = rashi(newMoon(jd, -1)); val adhik = ra == rashi(newMoon(jd, 1)); val amant = (ra + 1) % 12
        return (if (tithi(jd) > 15 && !adhik) (amant + 1) % 12 else amant) to adhik
    }
    private val cache = HashMap<LocalDate, Day>()
    @Synchronized fun of(date: LocalDate): Day = cache.getOrPut(date) { val t = sunrise(date); val (month, adhik) = monthAt(t); Day(date, tithi(t), month, adhik) }
}

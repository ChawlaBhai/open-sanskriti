package dev.opensanskriti
import android.graphics.*
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.opensanskriti.data.Library
import dev.opensanskriti.ui.App
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import java.io.File
import java.time.*

/** Draws the pictures of the README from the running app. Skipped unless asked for: tools/media.sh */
@RunWith(RobolectricTestRunner::class) @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(sdk = [34])
class MediaTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val dir: File get() = File(System.getProperty("media") ?: "build/media")
    private val ink = 0xFF17110A.toInt()
    private val anek by lazy { rule.activity.resources.getFont(R.font.anek_deva) }

    @Before fun asked() { Assume.assumeTrue("only for tools/media.sh", System.getProperty("media") != null); rule.mainClock.autoAdvance = false; on("2027-01-05") }
    @After fun back() { clock = Clock.systemDefaultZone() }
    private fun on(d: String) { clock = Clock.fixed(LocalDate.parse(d).atTime(9, 0).atZone(ZoneId.of("Asia/Kolkata")).toInstant(), ZoneId.of("Asia/Kolkata")) }

    // ---------- the app ----------
    private fun ui(f: () -> Unit) = rule.runOnUiThread { f() }
    private fun start() { val c = rule.activity; ui { Store.init(c); Library.load(c); Store.ready(); Store.size(30); Store.paper(false); Store.roman(false); Store.meaning(false); Store.english(false) }; rule.setContent { App() }; settle() }
    private fun settle() = repeat(6) { rule.mainClock.advanceTimeBy(200); rule.waitForIdle(); org.robolectric.shadows.ShadowLooper.idleMainLooper(50, java.util.concurrent.TimeUnit.MILLISECONDS) }
    private fun go(r: String) { ui { Nav.tab("home"); if (r != "home") Nav.go(r) }; settle() }
    /** the home page again, on another day */
    private fun home(d: String) { ui { Nav.tab("mine") }; settle(); on(d); ui { Nav.tab("home") }; settle() }
    private fun step(ms: Long = 50) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle(); org.robolectric.shadows.ShadowLooper.idleMainLooper() }
    private fun snap(): Bitmap { var b: Bitmap? = null; ui { val v = rule.activity.window.decorView; b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) } }; return b!! }
    private fun button(s: String): SemanticsNode = rule.onAllNodes(hasText(s, substring = true) and hasClickAction()).onLast().fetchSemanticsNode()
    private fun press(s: String): PointF { val n = button(s); rule.onAllNodes(hasText(s, substring = true) and hasClickAction()).onLast().performClick(); rule.waitForIdle(); return n.boundsInRoot.center.let { PointF(it.x, it.y) } }
    private fun clear(b: Bitmap, y: Int, gap: Int) = (0..gap).all { d -> val row = (y + d).coerceIn(0, b.height - 1); val first = b.getPixel(24, row); (24 until b.width - 24 step 2).all { b.getPixel(it, row) == first } }
    /** begins with a whole stanza at the top, and picks the first one after which the bottom edge cuts nothing either */
    private fun stanza(from: Int) { val list = rule.onAllNodes(hasScrollToIndexAction()).onFirst(); val low = list.fetchSemanticsNode().boundsInRoot.bottom.toInt()
        val size = Store.size
        for (gap in listOf(30, 16)) for (more in listOf(0, 1, -1, 2, -2, 3)) for (i in from..from + 8) { ui { Store.size(size + more) }; list.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollToIndex) { it(i) }; settle(); if (clear(snap(), low - gap - 2, gap)) return }
        throw AssertionError("no clean place to stop") }
    /** moves the page until no line of text is cut at its top or bottom edge */
    private fun whole() { val list = rule.onAllNodes(hasScrollToIndexAction()).onFirst(); val r = list.fetchSemanticsNode().boundsInRoot
        for (gap in listOf(26, 19, 13, 8)) repeat(70) { val b = snap(); if (clear(b, r.top.toInt(), gap) && clear(b, r.bottom.toInt() - gap - 2, gap)) return; list.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { it(0f, 6f) }; settle() }
        throw AssertionError("no clean place to stop") }

    // ---------- the stage ----------
    private fun mix(a: Int, b: Int, t: Float) = Color.rgb((Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt(), (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt(), (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt())
    private fun paint(size: Float, color: Int, w: Int) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = anek; fontVariationSettings = "'wght' $w"; textSize = size; this.color = color }
    private fun Canvas.say(s: String, x: Float, y: Float, size: Float, color: Int = ink, w: Int = 800, mid: Boolean = false) = drawText(s, x, y, paint(size, color, w).apply { if (mid) textAlign = Paint.Align.CENTER })
    private fun Canvas.sym(id: Int, cx: Float, cy: Float, s: Float) { val b = BitmapFactory.decodeResource(rule.activity.resources, id, BitmapFactory.Options().apply { inScaled = false }); drawBitmap(b, null, RectF(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)) }
    private fun stage(w: Int, h: Int, color: Int, round: Float = 44f, draw: Canvas.() -> Unit): Bitmap { val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val g = Canvas(b)
        g.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), round, round, Paint(1).apply { shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(mix(color, Color.WHITE, .3f), color, mix(color, Color.BLACK, .1f)), null, Shader.TileMode.CLAMP) }); g.draw(); return b }
    /** a plain phone around a picture of the app */
    private fun Canvas.phone(s: Bitmap, x: Float, y: Float, w: Float, touch: PointF? = null, glow: Float = 1f) { val k = w / s.width; val top = w * .075f; val low = w * .05f; val h = s.height * k + top + low; val e = w * .028f; val r = w * .115f
        for (i in 1..14) drawRoundRect(x - e - i * 2, y - e - i + 10, x + w + e + i * 2, y + h + e + i * 2.2f + 10, r + e + i * 2, r + e + i * 2, Paint(1).apply { this.color = Color.argb(7, 30, 12, 0) })
        drawRoundRect(x - e, y - e, x + w + e, y + h + e, r + e, r + e, Paint(1).apply { this.color = 0xFF2A262C.toInt() })
        save(); clipPath(Path().apply { addRoundRect(x, y, x + w, y + h, r, r, Path.Direction.CW) }); drawColor(s.getPixel(2, 2)); drawRect(x, y + h - low - 2, x + w, y + h, Paint().apply { this.color = s.getPixel(2, s.height - 3) })
        drawBitmap(s, null, RectF(x, y + top, x + w, y + top + s.height * k), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        drawCircle(x + w / 2, y + top * .52f, w * .015f, Paint(1).apply { this.color = 0xFF3A3540.toInt() })
        if (touch != null && glow > 0) { val cx = x + touch.x * k; val cy = y + top + touch.y * k; drawCircle(cx, cy, w * (.085f - .02f * glow), Paint(1).apply { this.color = Color.argb((120 * glow).toInt(), 255, 255, 255) }); drawCircle(cx, cy, w * .085f, Paint(1).apply { this.color = Color.argb((230 * glow).toInt(), 255, 162, 63); style = Paint.Style.STROKE; strokeWidth = w * .01f }) }
        restore() }
    private fun high(s: Bitmap, w: Float) = w * .125f + s.height * w / s.width
    private fun save(b: Bitmap, name: String) = File(dir, name).apply { parentFile!!.mkdirs() }.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    private var n = 0
    private fun frame(scene: String, b: Bitmap) = save(b, "$scene/%04d.png".format(n++))
    private fun fade(a: Bitmap, b: Bitmap, t: Float): Bitmap = a.copy(Bitmap.Config.ARGB_8888, true).also { Canvas(it).drawBitmap(b, 0f, 0f, Paint().apply { alpha = (255 * t).toInt() }) }

    // ---------- pictures that move, 20 a second ----------
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun hero() {
        start(); ui { Store.size(22) }; go("text/gayatri-mantra"); n = 0; val saffron = 0xFFFFA23F.toInt()
        var touch: PointF? = null; var glow = 0f
        fun shot() = frame("hero", stage(1200, 1000, saffron) { sym(R.drawable.sym_diya, 150f, 190f, 190f); say("Open", 66f, 370f, 92f); say("Sanskriti", 66f, 462f, 92f); say("Prayers in letters", 70f, 548f, 44f, w = 600); say("you can read.", 70f, 600f, 44f, w = 600)
            say("${Store.size}", 66f, 830f, 190f); say("letter size", 74f, 890f, 36f, w = 600)
            val s = snap(); phone(s, 690f, (1000 - high(s, 420f)) / 2, 420f, touch, glow); glow = (glow - .22f).coerceAtLeast(0f) })
        fun hold(k: Int) = repeat(k) { step(); shot() }
        fun tap(s: String, wait: Int) { touch = press(s); glow = 1f; hold(wait) }
        hold(14); repeat(9) { tap("बड़ा", if (it < 2) 9 else 5) }; hold(18); tap("काग", 34); tap("रात", 12); repeat(9) { tap("छोटा", 3) }; hold(8)
    }
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun days() {
        start(); n = 0
        val list = listOf("2027-01-03", "2027-01-04", "2027-01-05", "2027-01-06", "2027-01-07", "2027-01-08", "2027-01-09", "2027-10-29").map { d -> home(d); val t = Today(LocalDate.parse(d)); val s = snap(); val last = d == "2027-10-29"
            stage(1200, 1000, t.look.color) { sym(t.look.sym, 250f, 300f, 360f); say(if (last) "दीपावली" else weekday(t.date), 66f, 640f, 112f); say(if (last) "Diwali" else t.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH), 70f, 720f, 54f, w = 600); say("Home knows the day.", 70f, 890f, 40f, w = 600); phone(s, 690f, (1000 - high(s, 420f)) / 2, 420f) } }
        for ((i, a) in list.withIndex()) { repeat(if (i == list.lastIndex) 24 else 17) { frame("days", a) }; val b = list[(i + 1) % list.size]; for (k in 1..5) frame("days", fade(a, b, k / 6f)) }
    }
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun scroll() {
        start(); ui { Store.paper(true); Store.size(28); while (Store.speed < 6) Store.speed(Store.speed + 1) }; go("text/hanuman-chalisa"); stanza(3); n = 0
        var touch: PointF? = null; var glow = 0f; val all = ArrayList<Bitmap>()
        fun hold(k: Int) = repeat(k) { step(); all += stage(1200, 1000, 0xFFFF6B52.toInt()) { sym(R.drawable.sym_gada, 250f, 300f, 340f); say("Hands free", 66f, 610f, 92f); say("The page moves", 70f, 700f, 44f, w = 600); say("by itself, as fast", 70f, 752f, 44f, w = 600); say("as you read.", 70f, 804f, 44f, w = 600); val s = snap(); phone(s, 690f, (1000 - high(s, 420f)) / 2, 420f, touch, glow); glow = (glow - .12f).coerceAtLeast(0f) } }
        hold(14); touch = press("चलाएँ"); glow = 1f; hold(130); touch = press("रोकें"); glow = 1f; hold(4); val last = all.last()
        for (b in all) frame("scroll", b); for (k in 1..8) frame("scroll", fade(last, all[0], k / 9f))
    }
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun jaap() {
        start(); ui { Store.mantra("om-namah-shivaya"); repeat(97) { Store.bead() } }; go("jaap"); n = 0; var glow = 0f; val all = ArrayList<Bitmap>()
        fun hold(k: Int) = repeat(k) { step(); all += stage(1200, 1000, 0xFF9A88FF.toInt()) { sym(R.drawable.sym_mala, 250f, 290f, 360f); say("108 beads", 66f, 610f, 96f); say("Tap anywhere to count.", 70f, 700f, 42f, w = 600); say("A bell rings when", 70f, 752f, 42f, w = 600); say("the mala is full.", 70f, 804f, 42f, w = 600); val s = snap(); phone(s, 690f, (1000 - high(s, 420f)) / 2, 420f, PointF(470f, 900f), glow); glow = (glow - .15f).coerceAtLeast(0f) } }
        hold(12); repeat(11) { rule.onNodeWithText("कहीं भी छूएँ").performClick(); glow = 1f; hold(9) }; hold(26); val last = all.last()
        for (b in all) frame("jaap", b); for (k in 1..8) frame("jaap", fade(last, all[0], k / 9f))
    }

    // ---------- pictures that stand still ----------
    private fun row(name: String, color: Int, vararg s: Bitmap) { val w = 440f; val gap = 76f; val h = high(s[0], w) + 130; val all = s.size * w + (s.size - 1) * gap; save(stage(1600, h.toInt(), color) { s.forEachIndexed { i, b -> phone(b, (1600 - all) / 2 + i * (w + gap), 62f, w) } }, "still/$name.png") }
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun stills() {
        start(); ui { listOf("hanuman-chalisa", "om-jai-jagdish-aarti", "gayatri-mantra").forEach { Store.path(it) }; Store.tick("om-jai-jagdish-aarti") }
        on("2027-10-20"); go("calendar"); val cal = snap(); go("fest/diwali"); val fest = snap(); go("text/diwali-lakshmi-puja"); whole(); val puja = snap(); row("calendar", 0xFF8492FF.toInt(), cal, fest, puja)
        on("2027-01-05"); go("gods"); val lib = snap(); go("god/hanuman"); val god = snap(); go("search"); rule.onNode(hasSetTextAction()).performTextInput("hanuman"); settle(); Thread.sleep(600); settle(); Thread.sleep(300); settle(); row("library", 0xFF3FCDB4.toInt(), lib, god, snap())
        ui { Store.size(26); Store.meaning(true) }; go("text/hanuman-chalisa"); stanza(4); val mean = snap()
        ui { Store.meaning(false); Store.roman(true); Store.paper(true) }; go("text/hanuman-chalisa"); stanza(9); val rom = snap()
        ui { Store.english(true); Store.paper(false); Store.roman(false); Store.size(30) }; home("2027-01-05"); val en = snap(); ui { Store.english(false) }; row("languages", 0xFFFFCB45.toInt(), mean, rom, en)
        // every god with a colour and a symbol of their own
        val gods = LOOKS.keys.filter { it != "all" && Library.of(it).isNotEmpty() }.distinctBy { look(it).sym }; val cols = 7; val a = 188f; val g = 26f; val rows = (gods.size + cols - 1) / cols; val left = (1600 - cols * a - (cols - 1) * g) / 2
        save(stage(1600, (rows * (a + 54) + 90).toInt(), 0xFFFFEFCF.toInt()) { gods.forEachIndexed { i, id -> val inRow = if (i / cols == rows - 1) gods.size - (rows - 1) * cols else cols; val x = left + (cols - inRow) * (a + g) / 2 + i % cols * (a + g); val y = 50 + i / cols * (a + 54); val l = look(id)
            drawRoundRect(x, y, x + a, y + a * .86f, 40f, 40f, Paint(1).apply { shader = LinearGradient(x, y, x + a, y + a, intArrayOf(mix(l.color, Color.WHITE, .22f), l.color, mix(l.color, Color.BLACK, .1f)), null, Shader.TileMode.CLAMP) }); sym(l.sym, x + a / 2, y + a * .43f, a * .72f)
            val s = godName(id); var z = 27f; while (paint(z, ink, 700).measureText(s) > a + 10) z -= 1; say(s, x + a / 2, y + a * .86f + 36, z, ink, 700, true) } }, "still/gods.png")
        // eight of the nine widgets, as the app itself shows them
        fun Canvas.put(id: Int, x: Float, y: Float, w: Float): Float { val b = BitmapFactory.decodeResource(rule.activity.resources, id, BitmapFactory.Options().apply { inScaled = false }); val h = b.height * w / b.width; drawBitmap(b, null, RectF(x, y, x + w, y + h), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)); return y + h }
        save(stage(1600, 888, 0xFF6BA6FF.toInt()) { val w = 480f; val half = 228f
            put(R.drawable.w_date, 52f, put(R.drawable.w_all, 52f, 56f, w) + 56, w); put(R.drawable.w_path, 560f, put(R.drawable.w_today, 560f, 56f, w) + 64, w)
            val y = put(R.drawable.w_shloka, 1068f, 56f, w) + 26; put(R.drawable.w_one, 1068f, y, half); put(R.drawable.w_gods, 1068f, put(R.drawable.w_festival, 1068f + 252, y, half) + 26, w) }, "still/widgets.png")
        fun social(name: String, w: Int, h: Int, r: Float) { ui { Store.size(38); Store.paper(true) }; go("text/gayatri-mantra"); val s = snap(); home("2027-01-05"); val t = snap()
            save(stage(w, h, 0xFFFFA23F.toInt(), r) { sym(R.drawable.sym_diya, 150f, 150f, 170f); say("Open", 66f, 318f, 92f); say("Sanskriti", 66f, 410f, 92f); say("Prayers in letters you can read.", 70f, 486f, 36f, w = 600); say("For Android. Offline, no ads.", 70f, 540f, 32f, w = 500); phone(t, 690f, 60f, 250f); phone(s, 976f, 30f, 250f) }, "still/$name.png") }
        social("social", 1280, 640, 0f)
    }
}

package dev.opensanskriti
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.opensanskriti.data.Library
import dev.opensanskriti.ui.App
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import java.io.File

/** Draws every screen to build/shots on the computer. */
@RunWith(RobolectricTestRunner::class) @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
class ShotTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val out = File(System.getProperty("shots") ?: "build/shots").apply { mkdirs() }
    private fun shot(n: String, route: String? = null, scroll: Int = 0) {
        if (route != null) rule.runOnUiThread { Nav.tab("home"); if (route != "home") Nav.go(route) }
        repeat(6) { rule.mainClock.advanceTimeBy(200); rule.waitForIdle(); org.robolectric.shadows.ShadowLooper.idleMainLooper(50, java.util.concurrent.TimeUnit.MILLISECONDS) }
        if (scroll > 0) { repeat(scroll) { rule.onAllNodes(hasScrollToIndexAction()).onFirst().performTouchInput { swipeUp(durationMillis = 300) }; rule.mainClock.advanceTimeBy(900) }; rule.mainClock.advanceTimeBy(300) }
        File(out, "$n.png").outputStream().use { snap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun snap(): Bitmap { var b: Bitmap? = null; rule.runOnUiThread { val v = rule.activity.window.decorView; b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) } }; return b!! }
    @Test fun screens() {
        rule.mainClock.autoAdvance = false
        val c = rule.activity; Store.init(c); Library.load(c)
        rule.setContent { App() }
        shot("00-welcome"); rule.runOnUiThread { Store.size(30); Store.ready() }
        shot("01-home", "home"); 
        val a = Library.texts.filter { it.rank == 1 }.take(3); rule.runOnUiThread { a.forEach { Store.path(it.id) }; Store.tick(a[0].id) }
        shot("02-home-path", "home", 1); shot("03-home-low", "home", 3)
        shot("04-library", "gods"); shot("05-shelf", "shelf/aarti"); shot("06-god", "god/hanuman", 0); shot("06b-aarti", "text/" + (Library.best("vishnu", "aarti")?.id ?: "x")); shot("07-calendar", "calendar"); shot("08-mine", "mine"); shot("09-search", "search"); shot("10-settings", "settings"); shot("11-jaap", "jaap")
        shot("11b-fest", "fest/diwali"); shot("11c-puja", "text/diwali-lakshmi-puja", 1); shot("11d-katha", "text/budhvar-vrat-katha", 1); shot("11e-bhajan", "text/" + Library.texts.first { it.kind == "bhajan" }.id); shot("11f-widgets", "widgets")
        val x = Library.get("hanuman-chalisa") ?: a[0]; shot("12-reader", "text/${x.id}"); shot("13-reader-mid", null, 2)
        rule.runOnUiThread { Store.paper(true); Store.roman(true); Store.meaning(true) }; shot("14-paper"); rule.runOnUiThread { Store.paper(false); Store.roman(false); Store.meaning(false); Store.english(true) }
        shot("15-home-en", "home"); rule.runOnUiThread { Store.english(false) }
    }
    /** the largest letters (60) on the white page: what has to be pressed is still at least 48 dp */
    @Test fun largestLetters() {
        rule.mainClock.autoAdvance = false
        val c = rule.activity; Store.init(c); Library.load(c); val dp = c.resources.displayMetrics.density
        rule.runOnUiThread { Store.ready(); Store.english(false); Store.size(60); Store.paper(true) }
        rule.setContent { App() }
        fun big(s: String) { val b = rule.onNode(hasText(s) and hasClickAction()).fetchSemanticsNode().size; Assert.assertTrue("$s is ${b.width / dp} x ${b.height / dp} dp", b.height / dp >= 47.9f && b.width / dp >= 47.9f) }
        try {
            shot("20-settings-60", "settings"); big("छोटा"); big("बड़ा"); big("English"); big("होम स्क्रीन पर लगाएँ")
            shot("21-calendar-60", "calendar"); big("त्योहार")
            shot("22-reader-60", "text/hanuman-chalisa"); rule.onNodeWithContentDescription("और").performClick(); shot("23-reader-more-60"); big("परिवार को भेजें")
        } finally { rule.runOnUiThread { Store.english(false); Store.size(30); Store.paper(false); Nav.tab("home") } }
    }
}

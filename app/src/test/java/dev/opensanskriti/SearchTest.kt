package dev.opensanskriti
import dev.opensanskriti.data.Library
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class SearchTest {
    @Test fun everydaySpellings() {
        val c = RuntimeEnvironment.getApplication(); Library.load(c); val bad = ArrayList<String>()
        for ((q, id) in listOf("hanuman chalisa" to "hanuman-chalisa", "hanumaan chaleesa" to "hanuman-chalisa", "हनुमान चालीसा" to "hanuman-chalisa", "हनुमान चालिसा" to "hanuman-chalisa", "chalisa hanuman" to "hanuman-chalisa", "bajrang baan" to "bajrang-baan", "बजरंग बाण" to "bajrang-baan",
            "om jai jagdish" to "om-jai-jagdish-aarti", "jai jagdish hare" to "om-jai-jagdish-aarti", "ॐ जय जगदीश" to "om-jai-jagdish-aarti", "ओम जय जगदीश हरे" to "om-jai-jagdish-aarti", 
            "shiv tandav" to "shiv-tandav-stotram", "shiva tandava" to "shiv-tandav-stotram", "lingashtakam" to "lingashtakam", "लिंगाष्टकम" to "lingashtakam", "gayatri mantra" to "gayatri-mantra", "mahamrityunjay" to "mahamrityunjaya-mantra", "maha mrityunjaya mantra" to "mahamrityunjaya-mantra",
            "satyanarayan katha" to "satyanarayan-vrat-katha", "sunderkand" to "sundarkand", "sundar kand" to "sundarkand", "vishnu sahasranamam" to "vishnu-sahasranama", "ambe gauri" to "jai-ambe-gauri-aarti", 
            "gita" to "gita-01", "geeta" to "gita-01", "karwa chauth" to "karwa-chauth-puja", "vaishnav jan" to "vaishnav-jan-to-tene-kahiye", "diwali puja" to "diwali-lakshmi-puja", "राम रक्षा" to "ram-raksha-stotra", "भूत पिसाच निकट" to "hanuman-chalisa", "bhoot pisach nikat" to "hanuman-chalisa", "krishna bhajan" to "")) {
            val h = Library.search(c, q); val i = h.indexOfFirst { it.t.id == id }
            if (id.isNotEmpty() && i !in 0..2 || h.isEmpty()) bad += "$q -> want $id at $i, got ${h.take(4).map { it.t.id }}"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}

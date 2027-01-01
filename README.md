<div align="center">

<img src="app/src/main/res/drawable-nodpi/sym_diya.webp" width="96" alt="">

# Open Sanskriti

**Prayers in letters you can read.** Aartis, stotras, mantras, bhajans and vrat stories for Android. No ads, no login, no internet.

[![Build](https://github.com/ChawlaBhai/open-sanskriti/actions/workflows/build.yml/badge.svg)](https://github.com/ChawlaBhai/open-sanskriti/actions/workflows/build.yml)
[![Code: Apache-2.0](https://img.shields.io/badge/code-Apache--2.0-FFA23F)](LICENSE)
[![Android 8 or later](https://img.shields.io/badge/Android-8%20or%20later-3FCDB4)](#run-it)

<img src="docs/media/hero.webp" width="100%" alt="The Gayatri Mantra open in the app. Each tap on the plus button makes the letters larger, from size 22 to size 40, and another tap turns the page to the colour of paper.">

</div>

Old prayer books have small print, and videos of the same prayers start with an ad. This app is for older people who know what they want to read and only need to see it clearly. Every screen was made so that it can be used alone, without help.

This is the open-source edition of [Sanskriti](https://getsanskriti.vercel.app), made to be read, changed and built on. It has fewer texts than the app there, because it holds only texts that may be shared.

## Home knows the day

Tuesday opens with Hanuman, Friday with Lakshmi, and on Diwali the day itself comes first. The god's mantra, chalisa or stotra is one tap away. Below it is the daily list, to tick off as you read.

<img src="docs/media/days.webp" width="100%" alt="The home page through the week. Each day it takes the colour and the symbol of that day's god: the sun on Sunday, the trident on Monday, the mace on Tuesday, and a lotus on Diwali.">

## Made for reading

<table>
<tr>
<td width="50%"><img src="docs/media/scroll.webp" alt="The Hanuman Chalisa on a page the colour of paper, moving up by itself at the chosen speed."></td>
<td width="50%"><img src="docs/media/jaap.webp" alt="The jaap mala: a ring of 108 beads around a large number. Each tap fills a bead, and after the last one the mala count goes up."></td>
</tr>
<tr>
<td><b>The page scrolls by itself,</b> at your speed. Or the phone's Hindi voice reads it aloud. The volume keys turn the page.</td>
<td><b>A mala of 108 beads.</b> Tap anywhere to count. The bell is made from sine waves in <code>Sound.kt</code>.</td>
</tr>
</table>

**Meanings where we have them, Roman letters for those who can't read Devanagari, and screens in Hindi or English.**

<img src="docs/media/languages.webp" width="100%" alt="Three screens: the Hanuman Chalisa with its meaning in Hindi under each verse, the same text with every line in Roman letters, and the home page in English.">

## 584 texts, easy to find

138 stotras, 196 mantras and shlokas, 122 bhajans by Meera, Surdas, Kabir, Tulsidas, Tukaram and others, 48 vrat stories, 28 pujas step by step, 17 aartis, 16 lists of 108 names, the Hanuman Chalisa, and all 18 chapters of the Bhagavad Gita. Each names its sources. Search any way you type: हनुमान चालीसा, hanuman chalisa or hanumaan chaleesa.

<img src="docs/media/library.webp" width="100%" alt="Three screens: the library with its eight shelves, the page of Hanuman with his mantra and offerings, and the search finding texts in Hindi from a word typed in English.">

## Dates, worked out on the phone

Tithi, vrats and festivals for New Delhi, for any year, from the positions of the sun and the moon. Each festival opens its story, its puja and its prayers.

<img src="docs/media/calendar.webp" width="100%" alt="Three screens: the calendar before Diwali 2027 with the next vrats, the Diwali page with its texts, and the Lakshmi puja with the list of what you need.">

## Nine widgets

The day's god, the daily list, a shloka with its meaning, the next festival, a mala that counts on the home screen, and more.

<img src="docs/media/widgets.webp" width="100%" alt="Eight of the nine home screen widgets: everything on one card, today's date, the god of the day, the daily list, the shloka of the day, one prayer, the next festival, and eight gods.">

## A symbol for every god

The symbols were made for this app in Blender. [`art/symbols.py`](art/symbols.py) is the script, and they are yours to use under the code's licence.

<img src="docs/media/gods.webp" width="100%" alt="A wall of coloured tiles with symbols and names in Hindi, among them a modak for Ganesh, a trident for Shiv, a mace for Hanuman, a flute and peacock feather for Krishna, a bow for Ram and a veena for Saraswati.">

## Run it

You need JDK 17, Python 3 and the Android SDK (platform 35). Android Studio brings the JDK and the SDK. On the command line, set `ANDROID_HOME`, or write `sdk.dir=/path/to/sdk` into `local.properties`.

```bash
git clone https://github.com/ChawlaBhai/open-sanskriti.git
cd open-sanskriti
python3 tools/check.py             # checks every text
./gradlew :app:testDebugUnitTest   # calendar, search, links; also draws every screen into build/shots
./gradlew :app:assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug        # onto a connected phone or emulator, Android 8 or later
```

The pictures on this page are drawn from the running app on a computer, without a phone. `tools/media.sh` makes them again (it needs `img2webp` and `cwebp` from libwebp).

## How it is laid out

| Folder | What is inside |
|---|---|
| `data/` | the texts and lists, with [their own licence](data/LICENSE) |
| `tools/` | `check.py` checks the texts, `build.py` packs them into the app, `media.sh` draws the pictures |
| `app/src/main/java/dev/opensanskriti/data/` | loading and search (`Library.kt`), sun and moon (`Panchang.kt`), festival dates (`Almanac.kt`), Roman letters (`Translit.kt`) |
| `app/src/main/java/dev/opensanskriti/ui/` | the screens |
| `app/src/main/java/dev/opensanskriti/widget/` | home screen widgets |
| `art/` | the Blender script for the symbols |

## Add a text

1. Find a real source, and a second one to compare it with. Make sure the text is old enough to share. Never type a sacred text from memory.
2. Create `data/texts/your-text-id.json`:

   ```json
   {
    "id": "your-text-id",
    "kind": "stotra",
    "god": "shiv",
    "title": "...",
    "title_en": "...",
    "lang": "sa",
    "rank": 2,
    "about": "...",
    "about_en": "...",
    "sections": [{"type": "verse", "n": 1, "lines": ["...", "..."]}],
    "sources": [{"name": "...", "url": "https://..."}, {"name": "...", "url": "https://..."}],
    "checked": "two-source",
    "rights": "public-domain-collated"
   }
   ```
3. Run `python3 tools/check.py your-text-id`. It finds missing fields, loose matras, stray characters and gaps in the verse numbers.
4. Build. The text is on its shelf, on the god's page and in the search. Nothing else has to be registered.

All fields, and the rules for sources and rights, are in [data/README.md](data/README.md).

## Add a language

**A text in another language** written in Devanagari: add its code to `LANGS` in `tools/check.py` and use it in `lang`. For another script, also widen `OK` there (the letters that are allowed), add a font to `res/font`, and use it in `verse()` in `ui/Reader.kt`. The Roman line in `Translit.kt` reads Devanagari only.

**Another language for the screens:** every label is written in place as `t("हिन्दी", "English")`. The function `t` and the choice `english` are in `Store.kt`.

1. Turn `english` in `Store.kt` into a language code, and give `t` a third text that falls back to English when it is empty.
2. Add a chip for it in `Settings` in `ui/Screens.kt`.
3. Translate the labels you need, and add fields such as `title_mr` and `about_mr` to the data. List them in `META` in `tools/build.py` and read them in `TextMeta` in `Library.kt`.

## Make it yours

- **Name and id:** `app_name` in `res/values/strings.xml`, `applicationId` in `app/build.gradle.kts`.
- **Your city:** `LAT` and `LON` in `Panchang.kt`. Times are read as Indian time in `moonrise`.
- **Festivals:** add one with its rule to `data/lists/festivals.json`. The big days that change the home page are `BIG` in `Look.kt`.
- **Colours and symbols of the gods:** `LOOKS` in `Look.kt`.
- **What comes first:** `TOP` in `Library.kt`.
- **Release builds** are unsigned. Add your own `signingConfig`.

## What it does not do

- Many well-known aartis and chalisas are missing, among them the Hindi aartis of Ganesh and Lakshmi and the Shiv Chalisa. Their author or age could not be shown, so they were left out.
- Dates follow simple rules for New Delhi and can be a day away from a printed almanac. Ask your own pandit before a big vrat.
- There is no recorded audio. Reading aloud needs a Hindi voice on the phone.
- The English screens show the texts in Devanagari, with Roman letters if you switch them on. Many texts have no meaning written yet.

## Help out

[CONTRIBUTING.md](CONTRIBUTING.md) says how, and [docs/GOOD-FIRST-ISSUES.md](docs/GOOD-FIRST-ISSUES.md) has small tasks to begin with. A wrong word in a text is the most useful thing you can report. Automated helpers start with [AGENTS.md](AGENTS.md).

## Licence

Code under [Apache-2.0](LICENSE). The data has [its own licence](data/LICENSE): old texts are in the public domain, our own words are CC BY 4.0, and Sundarkand is ODbL 1.0. The Sanskriti name and logo are not included: see [NOTICE](NOTICE). Fonts and libraries are in [THIRD_PARTY.md](THIRD_PARTY.md).

<img src="app/src/main/res/drawable-nodpi/sym_diya.webp" width="96" alt="">

# Open Sanskriti

Aartis, stotras, mantras, bhajans and vrat stories in large letters, for Android. No ads, no login, no internet.

![Home, the aarti shelf, the reader and the calendar](docs/screens.webp)

Old prayer books have small print, and videos of the same prayers start with an ad. This app is for older people who know what they want to read and only need to see it clearly. Every screen was made so that it can be used alone, without help.

This is the open-source edition of [Sanskriti](https://getsanskriti.vercel.app), made to be read, changed and built on. It has fewer texts than the app there, because it holds only texts that may be shared.

## What it does

- **584 texts on the phone:** 138 stotras, 196 mantras and shlokas, 122 bhajans by Meera, Surdas, Kabir, Tulsidas, Tukaram and others, 48 vrat stories, 28 pujas step by step, 17 aartis, 16 lists of 108 names, the Hanuman Chalisa, and all 18 chapters of the Bhagavad Gita.
- **Home knows the day.** Tuesday opens with Hanuman, Diwali with Lakshmi.
- **Made for reading.** Letters grow with one tap. The page can look like paper, scroll by itself, or be read aloud by the phone's Hindi voice. The volume keys turn the page.
- **A daily list** to tick off, favourites, and morning and evening reminders.
- **Tithi, vrats and festivals,** worked out on the phone for New Delhi, for any year.
- **Jaap mala** with 108 beads, and nine home screen widgets.
- **Search any way you type:** हनुमान चालीसा, hanuman chalisa or hanumaan chaleesa.
- **Hindi or English screens,** and the text in Roman letters for those who can't read Devanagari.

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

The pictures on this page come from that test, which draws the real screens on a computer.

## How it is laid out

| Folder | What is inside |
|---|---|
| `data/` | the texts and lists, with [their own licence](data/LICENSE) |
| `tools/` | `check.py` checks the texts, `build.py` packs them into the app |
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

## Licence

Code under [Apache-2.0](LICENSE). The data has [its own licence](data/LICENSE): old texts are in the public domain, our own words are CC BY 4.0, and Sundarkand is ODbL 1.0. The Sanskriti name and logo are not included: see [NOTICE](NOTICE). Fonts and libraries are in [THIRD_PARTY.md](THIRD_PARTY.md).

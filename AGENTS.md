# Notes for automated helpers, and for people in a hurry

Open Sanskriti is an offline Android app with Hindu prayers in large letters, made for older readers. Kotlin and Jetpack Compose, one module. The texts are JSON files that a Python script checks and packs at build time.

## Commands

Needs JDK 17, Python 3 and the Android SDK (platform 35). Set `ANDROID_HOME`, or write `sdk.dir=/path/to/sdk` into `local.properties`.

```bash
python3 tools/check.py                 # all texts: has to end with "0 with errors"
python3 tools/check.py hanuman-chalisa # one text
./gradlew :app:testDebugUnitTest       # all tests; screens land in build/shots
./gradlew :app:assembleDebug           # app/build/outputs/apk/debug/app-debug.apk
tools/media.sh                         # README pictures, needs img2webp and cwebp
```

## Where things are

| What | Where |
|---|---|
| Texts | `data/texts/`, `data/odbl/texts/`; fields and rules in `data/README.md` |
| Gods, weekdays, festivals, vrat names | `data/lists/` |
| Loading and search | `app/src/main/java/dev/opensanskriti/data/Library.kt` |
| Sun, moon, tithi and festival dates | `Panchang.kt` and `Almanac.kt` in the same folder |
| Screens | `ui/`: `Home.kt`, `Reader.kt`, `Screens.kt`, shared parts in `Kit.kt` |
| Settings and daily state | `Store.kt`; today's date is `now()` there |
| Widgets | `widget/Widgets.kt` |
| Tests | `app/src/test/java/dev/opensanskriti/` |

## Rules that must not be broken

1. **Never write, complete or correct a sacred text from memory.** The `lines` of a text change only when a named source shows that they are wrong. If you have no source, open an issue instead.
2. **Never invent a source, an author or a date.** A text whose age can't be shown stays out.
3. **Meanings are written fresh,** not taken from a website or a book.
4. **No internet permission,** no analytics, no ads, no account. A test checks the permission.
5. **Every `rights` value must be true.** What they mean is in `data/LICENSE`. Files in `data/odbl/` stay under ODbL.
6. **Labels come in both languages:** `t("हिन्दी", "English")`.
7. **Large letters first.** Anything that can be pressed is at least 48 dp and works at letter size 60.

## Don't touch

- `app/src/main/assets/` is written by `tools/build.py` at every build.
- `LICENSE`, `NOTICE`, `data/LICENSE` and the files in `licenses/`.
- `docs/media/` by hand. Change `MediaTest.kt` and run `tools/media.sh`.

Before you finish: `tools/check.py` shows 0 errors, the tests pass, and `git diff data/` shows only lines you meant to change.

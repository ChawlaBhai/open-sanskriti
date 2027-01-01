# Good first tasks

Small, real and useful. Say on the issue that you are taking one.

1. **Speak any city.** `LAT` and `LON` in `app/src/main/java/dev/opensanskriti/data/Panchang.kt` are New Delhi. Add a small list of cities and a choice in `Settings` (`ui/Screens.kt`), and clear the caches in `Panchang.kt` when it changes. Done when a test in `CoreTest.kt` shows a different sunrise for Mumbai.
2. **English names for the ekadashis.** With English screens every one is called "Ekadashi". Add `name_en` to the 26 entries in `data/lists/vrats.json` and use it in `vrat()` in `data/Library.kt`.
3. **Meanings for a stotra.** Many texts have none. Pick one in `data/texts/`, write `meaning` and `meaning_en` for each section in your own words, and run `python3 tools/check.py <id>`. The lines themselves stay as they are.
4. **A second source for a one-source text.** `grep -l '"one-source"' data/texts/*.json` lists 45 texts. Compare one of them with another printed or open source, write differences into `notes`, and change `checked`.
5. **The middle dot sits too close to the next word.** In lines such as "आरती · विष्णु भगवान · 2 मिनट" the font draws the space unevenly. See `TextRow` in `ui/Kit.kt` and `Today.line` in `Look.kt`. Find a separator that looks even in both languages.

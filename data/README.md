# The texts

One JSON file per text, plus four lists. `tools/build.py` checks them and packs them into the app at every build. What you may do with them is in [LICENSE](LICENSE).

| Folder | What is inside |
|---|---|
| `texts/` | 583 texts |
| `odbl/texts/` | Sundarkand, made from DharmicData and under its licence |
| `lists/gods.json`, `days.json` | a short page for each god, and the god of each weekday |
| `lists/festivals.json` | festivals, each with the rule its date follows |
| `lists/vrats.json` | the names of the 26 ekadashis, the sankashti and pradosh days |

## Rules

1. **Nothing from memory.** A sacred text is copied from a real source, never retyped or filled in.
2. **Complete or not at all.** Every verse, with the opening and closing doha and the phalashruti where there is one.
3. **Two sources.** Compare with a second source. If there is only one, `checked` says `one-source` and the app shows that to the reader.
4. **Free to share.** Traditional texts and authors who died long ago. If you can't show that a text is old, leave it out. No film songs or modern bhajans.
5. **Meanings in your own words.** A translation from a website or a book belongs to whoever wrote it.
6. **Write differences down** in `notes`.

## Fields

| Field | Meaning |
|---|---|
| `id` | same as the file name |
| `kind` | aarti, chalisa, stotra, shloka, mantra, bhajan, namavali, katha, puja |
| `god`, `also` | whose text it is |
| `title`, `title_en`, `alt` | names, and other spellings for the search |
| `lang` | hi, awa, braj, sa, mr, gu, pa, raj. The text in Roman letters is generated from this |
| `author` | the poet, if known |
| `rank` | 1 almost every home knows it, 2 well known, 3 for devotees |
| `about`, `about_en`, `when` | what it is, and when it is read |
| `sections` | one stanza each: `type`, `lines`, and if you have them `n`, `meaning`, `meaning_en`. Puja steps have `title`, `do` and `links` |
| `sources` | `name` and `url` of each source |
| `checked` | `two-source` or `one-source` |
| `rights` | `public-domain`, `public-domain-collated`, `own-words` or `odbl` |
| `notes` | what differed between the sources |

## Festival rules

A `tithi` rule names the month (purnimant, as in North India), the paksha, the tithi, and the moment of the day at which the tithi has to be running: `dawn`, `sunrise`, `forenoon`, `noon`, `aparahna`, `sunset`, `dusk`, `midnight` or `moonrise`. `plus_days` moves the result. `solar` is the day the sun enters a sign. The code is in `data/Almanac.kt` and `data/Panchang.kt` of the app.

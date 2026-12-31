# Bengali, put aside

ChessForge spoke Bengali in versions 0.9.0 and 0.10.0. Since then it is in English only. Nothing in this folder is built, tested or kept up
to date. It is here so that nobody has to translate 45,000 words again.

- The texts are where they belong, below this folder: `values-bn/` of every module, `knowledge/bn/`, and `names.txt`, which says the names of
  all openings.
- `Languages.kt`, `languages.xml` and `Translated.kt` let a player choose a language, and tests look for words in it.
- `LanguagesTest`, `BengaliTest`, `TranslationTest` and `untranslated()` find whatever is missing or still in English.

**To bring it back:** move all of it to the same places in the project, and take the choice in the settings, the windows in Bengali
and the way pages are made again in another language from version 0.10.0 (`git diff v0.10.0 -- app feature/settings feature/play ui/testing`). Add
`"bn"` to `LANGUAGES` in `Blocks.kt`. Lint then names every text that is missing, and `TranslationTest` every line of the lessons that has changed.

The words for chess are in `docs/ASSESSMENT.md` of version 0.10.0, under "Languages".

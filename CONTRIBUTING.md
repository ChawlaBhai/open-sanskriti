# Contributing

Corrections to a text, new texts, festival rules and bug reports are all welcome.

1. **A wrong word in a text:** open an issue with the text's name, the line, and the book or page you compared it with. Nothing is changed from memory.
2. **A new text:** follow [data/README.md](data/README.md), name your sources, and run `python3 tools/check.py your-text-id`. If you can't show that the text is old, it can't go in.
3. **Code:** run `./gradlew :app:testDebugUnitTest` before you send a pull request. Open an issue first for anything larger than a small fix.
4. The app has no internet permission. Please keep it that way.
5. Be kind: [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
6. Every button needs to be easy to press and read at the largest letter size (60).

Code contributions are licensed under Apache-2.0. Meanings, stories and lists are licensed under CC BY 4.0, as [data/LICENSE](data/LICENSE) says.

# My Dictionary (Kotlin + Jetpack Compose)

An offline English dictionary you fill yourself.

**App**
- Add a word with its meaning, part of speech, pronunciation and an example sentence
- Everything is saved on the phone (private SharedPreferences, no internet)
- Dictionary-style list: A-Z sticky letter headers, serif headwords, italic part of speech
- Search by word or by meaning (best matches first); if nothing matches you can add it in one tap
- Word page with big headword, pronunciation, meaning and example; edit and delete
- Light and dark theme

**Widget (Jetpack Glance, 4x2)**
- Shows one saved word + its meaning
- **Next** cycles through your words, **+ Add** opens the add screen, tapping the word opens it in the app
- Updates automatically when you add, edit or delete words

First launch adds 5 sample words so the screen is not empty - just delete them.

## Run
1. Open this folder in Android Studio and let Gradle sync.
2. Run the `app` configuration.
3. Long-press the home screen -> Widgets -> My Dictionary.

## Version note
`gradle/libs.versions.toml` pins the Android Gradle Plugin (agp) and Kotlin versions, and
`gradle/wrapper/gradle-wrapper.properties` pins Gradle. If sync complains, copy those versions
from a project that already builds in your Android Studio.
\n\n### Light and dark theme\nUse the sun/moon control in the app header or the matching control on the home-screen widget. The selected theme is saved locally and shared by the app and widget.\n
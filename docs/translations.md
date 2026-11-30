# Translations guide

This guide shows where every text in Service Calendar lives and how to change it. **The app has one language, English, and no language switch.** All UI texts are Compose Multiplatform string resources in one file, so a language can be added without touching the screens (see [Adding a language](#adding-a-language)). No other language exists yet.

## What follows the phone and what does not

| Item | Follows the phone's language/region? | Where it comes from |
| --- | --- | --- |
| Month names, weekday names, the medium date format (calendar header, day heading, backup times) | **Yes, automatically** | Android: `Locale.getDefault()` in `shared/src@android/ui/calendar/LocaleDates.android.kt`. iOS: the first entry of the system's preferred languages in `shared/src@ios/ui/calendar/LocaleDates.ios.kt`. The small helpers that combine them are in `shared/src/ui/calendar/DateText.kt` |
| Decimal separator in amounts and percentages ("12,50" or "12.50") | **Yes, automatically** | `shared/src@android/money/LocaleFormat.android.kt`, `shared/src@ios/money/LocaleFormat.ios.kt`. On iOS the code reads `NSLocale.currentLocale` |
| All other UI text (buttons, titles, hints, dialogs, error messages, accessibility descriptions, the symbols on small buttons) | No, English | `shared/composeResources/values/strings.xml` |
| App name under the icon, Android backup notification | No, English | `androidApp/res/values/strings.xml` |
| App name on iOS | No, "Service Calendar" | `iosApp/src/Info.plist` (`CFBundleDisplayName`) |

Amounts are shown as plain numbers (whole part, separator, two decimals). There is no currency symbol and no thousands grouping, so there is nothing to translate there. The `D S T Q Q S S` weekday letters in the calendar header are the first letter of each localized weekday name.

## Where every text lives

| File | Texts |
| --- | --- |
| `shared/composeResources/values/strings.xml` | Every UI text of the shared screens (Android and iOS use the same file) |
| `androidApp/res/values/strings.xml` | `app_name` (name under the icon), `backup_channel_name` (name of the notification channel in Android settings, "Backup"), `backup_notification_title` (title of the short notification Android 11 and older may show while the backup on leaving the app runs, "Saving the backup to Google Drive") |
| `iosApp/src/Info.plist` | `CFBundleDisplayName`, the iOS app name |

`strings.xml` is grouped by key prefix:

| Prefix | Screen |
| --- | --- |
| `common_` | Words used in several places: Save, Cancel, OK, Close, Back, Loading…, list separator, "(archived)" |
| `shell_` | Bottom tabs, Settings list, page titles and subtitles |
| `calendar_` | Calendar, day cards, A / R / % labels, the scheduled-count dialog, accessibility descriptions |
| `entry_` | Day editor and the place picker |
| `catalog_` | Places and procedures lists and editors |
| `report_` | Reports |
| `backup_` | Backup screen, dialogs, status and error messages |
| `snapshot_` | Reasons shown when a backup file is rejected |
| `error_` | Messages for invalid input and limits |

To find a text, search for its words, for example `grep -n "Back Up Now" shared/composeResources/values/strings.xml`, then search the key (`backup_back_up_now`) in `shared/src` to see where it is shown.

### How the code uses them

- A composable reads a text with `stringResource(Res.string.backup_connect)` or, for counts, a `UiText.plural(Res.string.report_days_count_one, Res.string.report_days_count_other, n)` resolved with `asString()`. `Res` is generated from the XML at build time (package `app.servicecalendar.resources`).
- View models and state classes cannot read resources, so they hold a `UiText` (`shared/src/ui/UiText.kt`): a key plus arguments. The screen turns it into a string with `asString()`. Errors from the domain layer (`toUserMessage()`) and rejected backup files (`userMessage()`) are `UiText` too.
- Sentences are single strings with numbered placeholders (`%1$s` text, `%1$d` number), never glued from pieces, so a translator controls word order and punctuation. Counts are pairs of strings, `<key>_one` and `<key>_other` ("1 entry" / "5 entries"), and the code chooses between them with the English rule (`englishPluralIsOne` in `UiText.kt`: only exactly 1 is "one"). They are not `<plurals>` blocks: the library picks a plural form by the phone's language, not by the language of the text file, so an English-only app on a Portuguese or Ukrainian phone would show "0 price" or "21 entry". This rule also works for Portuguese: `_one` is used for exactly 1 and `_other` for every other number, so 0 gets the plural form ("0 entradas"). A language with more than two forms (for example Ukrainian) needs that selection changed in `UiText.kt` first.
- Text that is user data (place and procedure names, dates, amounts) is passed in as an argument, not stored in the XML.

## Change an existing text

1. Find the key in `shared/composeResources/values/strings.xml`.
2. Edit the text. Keep every placeholder (`%1$s`, `%2$d`, …); you may move it within the sentence, but do not remove or renumber it. Special characters depend on the file:
   - `shared/composeResources/values*/strings.xml`: quotation marks, apostrophes and a literal `%` (for example `Percent: %`) are written as they are. A backslash before them (`\'`, `\"`) would be shown on screen. Write `&` as `&amp;` and `<` as `&lt;`. Spaces at the start or end are kept.
   - `androidApp/res/values*/strings.xml` (Android's own resource rules): write an apostrophe as `\'` (an unescaped one fails the build) and a quotation mark as `\"` (an unescaped one disappears). `&` and `<` as above.
3. Keep short texts short: buttons and tabs have limited room. Check long texts on a small phone.
4. Rebuild and check (see [Rebuild](#rebuild-after-a-change)).

To add a text: add a `<string name="area_what">` (for a count, a `_one` / `_other` pair) with the right prefix, then use `Res.string.area_what` in code. The unit test `StringsResourceTest` fails when a key is used in code but missing, or declared but never used, or when placeholders are numbered with gaps.

The app name is changed in two places: `app_name` in `androidApp/res/values/strings.xml` and `CFBundleDisplayName` in `iosApp/src/Info.plist`.

## Adding a language

No other language is added yet, but the texts are ready for it. Example for Portuguese (`pt`, used for both Brazil and Portugal):

1. Create the folder `shared/composeResources/values-pt` and copy `shared/composeResources/values/strings.xml` into it. Do not change the English file in `values`: it is the fallback.
2. In the copy, translate only the text between `>` and `<`. Keep every `name="…"` key, the `<resources>` lines and every placeholder (`%1$s`, `%2$d`, …). Translate both texts of each `_one` / `_other` pair (see the plural note above). Special characters: see [Change an existing text](#change-an-existing-text), step 2.
3. Optional: the app name and the backup notification go into `androidApp/res/values-pt/strings.xml` (copy of `androidApp/res/values/strings.xml`, with Android's escaping rules).
4. Build and install the release APK as in [Rebuild after a change](#rebuild-after-a-change).

The library picks the text by the phone's language (a `pt-BR` phone uses `values-pt`) and falls back to English for any key that is missing, so a translation can be done step by step. A phone set to English keeps showing English. Both builds (`./kotlin` and Gradle) pick the folders up without a settings change. `StringsResourceTest` checks only the English file.

Other things to check when a language is added:

- The Android app name and notification texts: `androidApp/res/values-<code>/strings.xml`.
- The iOS app name: `<code>.lproj/InfoPlist.strings`. Compose resources and the date code (`LocaleDates.ios.kt`) read `NSLocale.preferredLanguages`, which `CFBundleLocalizations` does not filter. Only `NSLocale.currentLocale` (the decimal separator, `LocaleFormat.ios.kt`) is limited to the languages the app declares in `CFBundleLocalizations` in `iosApp/src/Info.plist`, so a new language should be listed there too for the number format. Check it on an iPhone set to that language.
- Month names, weekday names and the decimal separator already follow the phone; check them as well.

## Rebuild after a change

### Android

An APK that updates the installed app must be a **release** build signed with the **same release key** as the installed one. The key also matters for Google sign-in: Google matches the app by package name (`app.servicecalendar`) and the SHA-1 of the signing key. The key is not part of the source code: you need `release.jks`, its password, and the file `androidApp/keystore.properties` that points to it (see README, [Release signing](../README.md#release-signing-android)). Never create a new key to update an installed app: an APK signed with another key does not install over it, and its Google sign-in fails.

1. Install [Android Studio](https://developer.android.com/studio), open the project folder (the one with `settings.gradle.kts`) and wait for Gradle sync. This installs the Android SDK and writes `local.properties`.
2. Put `release.jks` outside the project and create `androidApp/keystore.properties` (on Windows write the path with forward slashes, for example `storeFile=C:/keys/release.jks`).
3. In Android Studio's **Terminal** tab (it opens in the project folder) run:

   Mac:

   ```sh
   export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
   ./gradlew :androidApp:assembleRelease
   ```

   Windows (PowerShell, the default terminal):

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   .\gradlew.bat :androidApp:assembleRelease
   ```

4. The result is `androidApp/build/outputs/apk/release/androidApp-release.apk`. If only `androidApp-release-unsigned.apk` is there, `keystore.properties` was not found: fix it and build again; the unsigned file cannot be installed.
5. Copy the APK to the phone, open it and tap **Update**. The data stays, because the package name and the key are the same.

Do not use **Run** in Android Studio for a phone with the release app: it builds the `debug` variant, signed with the local debug key, which cannot update the release app. If Android Studio or the phone offers to uninstall the existing app, decline: uninstalling deletes the data on the phone.

Version number: an APK with the same `versionCode` installs over the existing app as an update; Android rejects only a lower `versionCode`. So a translation-only rebuild can keep `versionCode 3` / `versionName "1.2"`. Raise both (in `androidApp/module.yaml` and `androidApp/build.gradle.kts`, which must match) for a new release, and always for a Google Play upload, which needs a higher `versionCode` each time.

The `./kotlin build -m androidApp -v release` build gives `build/tasks/_androidApp_buildAndroidRelease/gradle-project-release.apk` with the same `keystore.properties`. It can keep an old APK when only a resource file changed; if the APK still shows the old text, run `./kotlin clean` first.

To check the signature, run `apksigner verify --print-certs <apk>` (in the SDK's `build-tools/<version>` folder): the SHA-1 must be the release key's (`88:2F:25:CF:…:0F:55`). `keytool -printcert -jarfile` does not work for this APK (no v1 signature with `minSdk 24`).

### iOS

```sh
./kotlin build -m iosApp                      # builds the shared code and the resources once
```

Then open `iosApp/module.xcodeproj` in Xcode, choose your Team and run on the iPhone or Archive (see README, "iOS in Xcode"). Raise `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` for a new release.

## Check the result

1. Walk through every screen: Calendar, a day card, the day editor, Settings, Places, Procedures, Reports, Backup. Look for cut-off text and overlapping buttons.
2. Open **Settings > Backup** and trigger the dialogs (Disconnect, Replace Backup) to see the long texts and error messages.
3. Run `./kotlin test` (and `./gradlew :shared:testAndroidHostTest`) to make sure the tests still pass. Tests compare texts by resource key (for example `backup_error_network`), not by the English wording, so changing a wording does not break them.

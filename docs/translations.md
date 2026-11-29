# Translations guide

This guide shows where every text in Service Calendar lives and how to change it. **The app has one language, English, and no language switch.** All UI texts are Compose Multiplatform string resources in one file, so a language can be added later without touching the screens (see [Adding a language later](#adding-a-language-later)). No other language exists yet.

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
- Sentences are single strings with numbered placeholders (`%1$s` text, `%1$d` number), never glued from pieces, so a translator controls word order and punctuation. Counts are pairs of strings, `<key>_one` and `<key>_other` ("1 entry" / "5 entries"), and the code chooses between them with the English rule (`englishPluralIsOne` in `UiText.kt`: only exactly 1 is "one"). They are not `<plurals>` blocks: the library picks a plural form by the phone's language, not by the language of the text file, so an English-only app on a Portuguese or Ukrainian phone would show "0 price" or "21 entry". A language with other plural rules (for example Ukrainian, or Portuguese where 0 is singular) needs that selection changed in `UiText.kt` first.
- Text that is user data (place and procedure names, dates, amounts) is passed in as an argument, not stored in the XML.

## Change an existing text

1. Find the key in `shared/composeResources/values/strings.xml`.
2. Edit the text. Keep every placeholder (`%1$s`, `%2$d`, …); you may move it within the sentence, but do not remove or renumber it. A quotation mark inside the text is written as it is, without a backslash (`"`), and so is a literal `%` (for example `Percent: %`). Spaces at the start or end are kept.
3. Keep short texts short: buttons and tabs have limited room. Check long texts on a small phone.
4. Rebuild and check (see [Rebuild](#rebuild-after-a-change)).

To add a text: add a `<string name="area_what">` (for a count, a `_one` / `_other` pair) with the right prefix, then use `Res.string.area_what` in code. The unit test `StringsResourceTest` fails when a key is used in code but missing, or declared but never used, or when placeholders are numbered with gaps.

The app name is changed in two places: `app_name` in `androidApp/res/values/strings.xml` and `CFBundleDisplayName` in `iosApp/src/Info.plist`.

## Adding a language later

Not done, and not needed now. The texts are ready for it. The Compose Multiplatform way is one more folder next to `values`, for example `shared/composeResources/values-pt/strings.xml`, with the same keys translated (every `_one` / `_other` pair translated, placeholders kept; see the plural note above). The library then picks the text by the phone's language and falls back to the English `values/` for any key that is missing. Both builds (`./kotlin` and Gradle) pick the folder up without a settings change.

Other things to do when a language is actually added, and to verify on a device at that time:

- The Android app name and notification texts: `androidApp/res/values-<code>/strings.xml`.
- The iOS app name: `<code>.lproj/InfoPlist.strings`. Compose resources and the date code (`LocaleDates.ios.kt`) read `NSLocale.preferredLanguages`, which `CFBundleLocalizations` does not filter. Only `NSLocale.currentLocale` (the decimal separator, `LocaleFormat.ios.kt`) is limited to the languages the app declares in `CFBundleLocalizations` in `iosApp/src/Info.plist`, so a new language should be listed there too for the number format. Check it on an iPhone set to that language.
- Month names, weekday names and the decimal separator already follow the phone; check them as well.

## Rebuild after a change

Android:

```sh
./kotlin build -m androidApp -v release       # build/tasks/_androidApp_buildAndroidRelease/gradle-project-release.apk
./gradlew :androidApp:assembleRelease         # androidApp/build/outputs/apk/release/androidApp-release.apk (needs JAVA_HOME, see README)
```

Or open the project in Android Studio and press Run (see README, "Building with Android Studio"). The `./kotlin` build can keep an old APK when only a resource file changed; if the APK still shows the old text, run `./kotlin clean` first. Version number: raise `versionCode` and `versionName` in `androidApp/module.yaml` (and `androidApp/build.gradle.kts`) before giving the APK to users, otherwise Android will not update over an installed copy with the same code.

iOS:

```sh
./kotlin build -m iosApp                      # builds the shared code and the resources once
```

Then open `iosApp/module.xcodeproj` in Xcode, choose your Team and run on the iPhone or Archive (see README, "iOS in Xcode"). Raise `MARKETING_VERSION` and `CURRENT_PROJECT_VERSION` for a new release.

## Check the result

1. Walk through every screen: Calendar, a day card, the day editor, Settings, Places, Procedures, Reports, Backup. Look for cut-off text and overlapping buttons.
2. Open **Settings > Backup** and trigger the dialogs (Disconnect, Replace Backup) to see the long texts and error messages.
3. Run `./kotlin test` (and `./gradlew :shared:testAndroidHostTest`) to make sure the tests still pass. Tests compare texts by resource key (for example `backup_error_network`), not by the English wording, so changing a wording does not break them.

# Ethiopic Widgets

Two Android home-screen widgets that work in Kvaesitso (and any launcher that hosts Android widgets):

- **Ethiopian calendar**: month grid, 13 months, Geez numerals. Tap ‹ › to change month, tap the title to return to today.
- **Ethiopian clock**: 12-hour Ethiopian time in Geez numerals (the day starts at 6:00, so 7:30 shows as ፩:፴). On the hour it reads "፲፪ ሰዓት" because Geez has no zero.

## Build
Open this folder in Android Studio and run, or use `gradle assembleDebug` (Android Studio creates the Gradle wrapper on first sync). The APK ends up in `app/build/outputs/apk/debug/`.

## Add to Kvaesitso
Install the APK, open Kvaesitso's widget panel, enter its edit mode, add a widget and choose the Ethiopian calendar or clock.

## Notes
- All date and numeral logic lives in `Ethiopic.kt` and has no Android imports.
- The clock refreshes once a minute with an alarm. On Android 12 and up the exact-alarm permission is granted automatically (`USE_EXACT_ALARM`). Without it, updates can lag by a few minutes.
- The week starts on Sunday; change `WEEKDAYS_*` and `weekday()` use in `CalendarWidget.kt` for a Monday start.

# ShabbatAlarm

An Android alarm clock for Shabbat-observant Jews. Kotlin + Jetpack Compose, single `app` module.

## Working rules

- **Small, focused changes.** One feature or step at a time, each one building and testable on its own. Prefer several small commits over one big one.
- **Keep [PROGRESS.md](PROGRESS.md) up to date.** Tick items and add new ones in the same commit as the work.
- **No new libraries without discussing them first:** what it's for, and why the built-in option isn't enough.

## Environment

- Windows 11, Android Studio, testing on the **emulator**.
- Use the Gradle wrapper from PowerShell: `.\gradlew.bat assembleDebug`, `.\gradlew.bat test`, `.\gradlew.bat lint`.
- Package / applicationId: `com.ofirtal.shabbatalarm`. minSdk 26, target/compile SDK 37.
- Dependencies are declared in `gradle/libs.versions.toml` (version catalog) — add new ones there, not as raw strings in `app/build.gradle.kts`.

## What the app does

Bottom navigation with three tabs (a fourth **Calendar** tab may be added later — keep navigation easy to extend):

1. **Alarms** — create, edit, enable/disable alarms.
2. **Zmanim** — today's halachic times for the user's location, each with a short explanation of what it is.
3. **World Clock** — current time in user-chosen cities.

### Alarm behavior

- **Normal mode:** works like a regular alarm — full-screen ringing UI with **Stop** and **Snooze**.
- **No-touch mode (Shabbat / Yom Tov):** the alarm rings for a set duration and then **stops by itself**. No buttons, no full-screen activity, **the screen stays off**. The user should never need to touch the phone.
- No-touch mode turns on **automatically** from **candle lighting until Havdalah** on Shabbat and Jewish holidays (including back-to-back days such as Shabbat followed by Yom Tov).
- The user can also turn no-touch mode on **manually** (e.g. a global toggle and/or per alarm).
- The decision "normal vs. no-touch" is made **when the alarm fires**, not when it is scheduled, because the user may set the alarm on a weekday for a time that falls on Shabbat.

## Libraries and key decisions

- **KosherJava Zmanim** (`com.kosherjava:zmanim`, from Maven Central) for all zmanim and the Jewish calendar. Do not hand-roll astronomical or calendar calculations.
  - `ZmanimCalendar` + `GeoLocation` for times (candle lighting, tzais/Havdalah, sunrise, etc.). Version 3.x returns `java.time.Instant`.
  - `JewishCalendar` for Shabbat/Yom Tov detection (e.g. `isAssurBemelacha()`, `hasCandleLighting()`); respect the Israel vs. diaspora setting (`inIsrael`).
  - Check Maven Central for the current version before adding it.
- **Storage:** Room for alarms (`data/alarm`, with migrations when the table changes) and DataStore for settings (`SettingsRepository`). Screens read data through a ViewModel exposing a `StateFlow`.
- **Per-alarm settings:** time, repeat days, label, sound, ring length (no-touch) and snooze count. Snooze count = Snooze presses on normal days, automatic re-rings 5 minutes apart in no-touch mode.
- **Alarm scheduling:** `AlarmManager.setAlarmClock()` (exact, works in Doze, shows the alarm icon). Needs exact-alarm permission handling on newer Android versions.
- **Ringing:** a foreground service plays the sound. Normal mode shows a full-screen-intent activity; no-touch mode does not wake the screen and stops the service after the configured duration.
- **Reboot:** alarms must be rescheduled after boot (`BOOT_COMPLETED` receiver).

## Code rules

- **No hard-coded user-facing text.** Every string goes in `res/values/strings.xml` and is read with `stringResource(...)` / `getString(...)`. The app is English now; Hebrew (`values-iw`) will be added later.
- **English text is for non-Hebrew speakers.** Use the common English wording that English-speaking Jews use (e.g. "Candle lighting", "Shabbat ends", "Midday (Chatzot)"), not transliterated Israeli Hebrew ("Knisat Shabbat"). Add a Hebrew term in brackets only where English speakers commonly use it. The Hebrew wording (כניסת שבת, יציאת שבת…) goes in the Hebrew version. When the Hebrew version needs different words for cases that are the same in English, keep separate string keys anyway.
- **RTL-ready layouts.** `android:supportsRtl="true"` is already set. In Compose use `start`/`end` (never `left`/`right`) for padding and alignment, and use `AutoMirrored` icons for directional icons (arrows, back).
- Format times and dates with the shared helpers in `ui/common/TimeFormat.kt` (`formatTime`, `formatLongDate`). They are locale-aware and follow the app's 12h/24h choice (`LocalUse24Hour`), falling back to the phone's setting.
- Keep halachic/calendar logic out of composables — put it in plain Kotlin classes so it can be unit-tested with JUnit (`app/src/test`).
- Package layout:
  - `ui/` — Compose screens per tab (`ui/alarms`, `ui/zmanim`, `ui/worldclock`), shared UI in `ui/common`, and `ui/theme`.
  - `alarm/` — alarm logic (repeat days, zmanim quick picks); later scheduling, receivers, ringing service.
  - `zmanim/` — wrappers around KosherJava (zmanim + "is it Shabbat/Yom Tov now?").
  - `location/` — built-in cities for zmanim and the World Clock.
  - `worldclock/` — time-difference logic.
  - `data/` — storage of alarms and settings.

# ShabbatAlarm

An Android alarm clock for Shabbat-observant Jews. Kotlin + Jetpack Compose, single `app` module.

## How to work with me (the developer)

I'm a student and a **beginner**. In my degree I've learned C++, Python, and Java, but I'm new to Kotlin and Android. This project is how I learn. Please:

- **Explain in simple language.** Avoid jargon, or explain it the first time you use it. Add a short code example when it helps.
- **Compare Kotlin to languages I know.** When you introduce a Kotlin concept, compare it to Java (or Python/C++) when that helps, e.g. "`data class` is like a Java class where `equals`, `hashCode` and `toString` are written for you."

- **Plan before coding.** For anything bigger than a one-line fix, describe the plan (which files, which classes, why) and wait for my OK.
- **Make small changes.** One feature or one step at a time, so each change builds and can be tested on its own. Prefer several small commits over one big one.
- **Explain your choices.** When you pick an API, library, or pattern, say briefly *why* and what the alternative was. Point out Android-specific gotchas (permissions, background limits, lifecycle).
- **Keep [PROGRESS.md](PROGRESS.md) up to date.** It's my checklist of what's done and what's next, in short, simple phrases. Tick items and add new ones in the same commit as the work.
- **Don't add libraries without asking.** Say what it is for and why the built-in option isn't enough.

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
  - `ComplexZmanimCalendar` + `GeoLocation` for times (candle lighting, tzais/Havdalah, sunrise, etc.).
  - `JewishCalendar` for Shabbat/Yom Tov detection (e.g. `isAssurBemelacha()`, `hasCandleLighting()`); respect the Israel vs. diaspora setting (`inIsrael`).
  - Check Maven Central for the current version before adding it.
- **Alarm scheduling:** `AlarmManager.setAlarmClock()` (exact, works in Doze, shows the alarm icon). Needs exact-alarm permission handling on newer Android versions.
- **Ringing:** a foreground service plays the sound. Normal mode shows a full-screen-intent activity; no-touch mode does not wake the screen and stops the service after the configured duration.
- **Reboot:** alarms must be rescheduled after boot (`BOOT_COMPLETED` receiver).

## Code rules

- **No hard-coded user-facing text.** Every string goes in `res/values/strings.xml` and is read with `stringResource(...)` / `getString(...)`. The app is English now; Hebrew (`values-iw`) will be added later.
- **English text is for non-Hebrew speakers.** Use the common English wording that English-speaking Jews use (e.g. "Candle lighting", "Shabbat ends", "Midday (Chatzot)"), not transliterated Israeli Hebrew ("Knisat Shabbat"). Add a Hebrew term in brackets only where English speakers commonly use it. The Hebrew wording (כניסת שבת, יציאת שבת…) goes in the Hebrew version. When the Hebrew version needs different words for cases that are the same in English, keep separate string keys anyway.
- **RTL-ready layouts.** `android:supportsRtl="true"` is already set. In Compose use `start`/`end` (never `left`/`right`) for padding and alignment, and use `AutoMirrored` icons for directional icons (arrows, back).
- Format times and dates with locale-aware APIs (`java.time` + `DateTimeFormatter.ofLocalizedTime`), not hand-built strings.
- Keep halachic/calendar logic out of composables — put it in plain Kotlin classes so it can be unit-tested with JUnit (`app/src/test`).
- Suggested package layout as the app grows (create folders only when needed):
  - `ui/` — Compose screens per tab (`ui/alarms`, `ui/zmanim`, `ui/worldclock`) and `ui/theme`.
  - `alarm/` — scheduling, receivers, ringing service.
  - `zmanim/` — wrappers around KosherJava (zmanim + "is it Shabbat/Yom Tov now?").
  - `data/` — storage of alarms and settings.

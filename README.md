# ShabbatAlarm

An Android alarm clock made for Shabbat.

On regular days it's a normal alarm clock with Stop and Snooze. On Shabbat and Jewish holidays, from candle lighting until Havdalah, it switches to a no-touch mode by itself: the alarm rings for a set time and stops on its own, with no buttons and the screen off. The app also shows daily zmanim for cities in Israel and abroad, and has a world clock.

The idea came from guard duty: my religious friends had nothing to wake them up for their Shabbat shifts without waking everyone else too.

<p>
  <img src="docs/screenshots/alarms.png" width="200" alt="Alarms list">
  <img src="docs/screenshots/edit-alarm.png" width="200" alt="Editing an alarm">
  <img src="docs/screenshots/zmanim.png" width="200" alt="Daily zmanim">
  <img src="docs/screenshots/world-clock.png" width="200" alt="World clock">
</p>

## Tabs

- **World Clock**: the current time in cities you choose.
- **Alarms**: create and manage your alarms. The app opens here.
- **Zmanim**: today's halachic times for your location, with a short explanation of each one.

## Tech

- **Kotlin** and **Jetpack Compose** (Material 3)
- **Android**, minimum Android 8.0 (API 26)
- [KosherJava Zmanim](https://github.com/KosherJava/zmanim) for zmanim and the Jewish calendar
- Room (SQLite) for alarms, Jetpack DataStore for settings, and ViewModel for screen data
- JUnit unit tests and instrumented tests on the emulator
- The app is in English. All text is in `strings.xml`, and the layouts support right-to-left (RTL) so Hebrew can be added later.

## How to run

Clone the repo, open it in Android Studio and run the `app` configuration (Android 8.0+).

## Status

In development.

**Working**
- Daily zmanim for 12 cities
- World clock with 26 cities
- Creating and editing alarms

**Next**
- Alarm ringing with Stop and Snooze
- Automatic Shabbat mode
- Hebrew version

---

Built by Ofir Tal, with Claude Code as an AI partner.

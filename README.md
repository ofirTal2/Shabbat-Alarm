# ShabbatAlarm

An Android alarm clock for religious Jews.

On regular days it works like a normal alarm, with **Stop** and **Snooze**. On **Shabbat and Jewish holidays** (from candle lighting until Havdalah) alarms switch automatically to **no-touch mode**: they ring for a set time and stop by themselves, with no buttons and the screen staying off, so you never need to touch the phone. No-touch mode can also be turned on manually.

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

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone the repo:
   ```
   git clone https://github.com/ofirTal2/Shabbat-Alarm.git
   ```
3. In Android Studio, choose **File → Open** and select the project folder. Wait for Gradle sync to finish.
4. Create an emulator in **Device Manager**, or connect a phone with USB debugging turned on.
5. Click **Run ▶**.

## Status

**Done**
- [x] Bottom navigation with three tabs (World Clock · Alarms · Zmanim), opening on Alarms
- [x] Tab bar mirrors automatically in RTL
- [x] Zmanim screen with KosherJava: today's times, the Hebrew date, and an explanation for each time
- [x] Main zmanim by default, with a "Show all zmanim" button
- [x] City picker with 12 built-in cities in Israel and abroad (2nd day of Yom Tov outside Israel), remembered between launches
- [x] World Clock: 26 cities, live time and difference from your phone, add with +, swipe left to remove (with Undo)
- [x] Alarms list: on/off switch, swipe left to delete (with Undo)
- [x] Add and edit alarms: flickable hour and minute axes, zmanim quick picks, repeat days, label, sound, ring length and snooze
- [x] 12h / 24h switch for the whole app

**Planned**
- [ ] Select and delete many alarms at once
- [ ] Alarms ring on time, with Stop and Snooze
- [ ] Automatic no-touch mode on Shabbat and holidays, plus a manual toggle
- [ ] Setting to change the candle-lighting minutes
- [ ] Use the phone's GPS location for zmanim
- [ ] Custom colors and theme
- [ ] Hebrew translation
- [ ] Calendar tab

---

Built by Ofir Tal using Claude Code as an AI pair programmer. I designed the features, reviewed every change, and tested on the Android emulator.

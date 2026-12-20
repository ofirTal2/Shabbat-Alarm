# Progress

A simple checklist of everything done so far, and what's next.

## 🛠️ Setup
- [x] Looked at the empty Android Studio project
- [x] Wrote **CLAUDE.md**: notes for Claude about the app and how I learn
- [x] Connected the folder to GitHub
- [x] Wrote **README.md**
- [x] Made the repo **public**, with my email hidden and personal notes kept off GitHub

## 📱 Bottom navigation (3 tabs)
- [x] 3 tab icons: clock, alarm, sunrise
- [x] Tab names in `strings.xml`
- [x] `AppTab` list: World Clock, Alarms, Zmanim
- [x] An empty screen for each tab
- [x] The bottom bar
- [x] The app opens on **Alarms**
- [x] Rotating the phone keeps the same tab
- [x] Back → Alarms → exit
- [x] The bar flips in Hebrew (RTL)

## 🌅 Zmanim: the "brain"
- [x] Added the **KosherJava** library
- [x] `ZmanimCalculator`: gives the day's times
- [x] GRA opinion for Shema and Shacharit
- [x] Candle lighting only before Shabbat or a holiday
- [x] "Shabbat ends" only at the end of Shabbat or a holiday
- [x] Sunrise and sunset at sea level, so everything matches

## 🌍 Cities
- [x] **12 cities**: 4 in Israel, 8 abroad
- [x] Each city has coordinates, time zone, Israel/abroad, and candle-lighting minutes
- [x] Outside Israel: 2nd day of Yom Tov
- [x] Times show in the **city's** time zone

## 💾 Saving settings
- [x] Added **DataStore**
- [x] `SettingsRepository`: saves the city and the "show all" choice
- [x] Unknown city → Jerusalem (no crash)

## 🧠 ViewModel
- [x] Added the **ViewModel** libraries
- [x] Updated the lifecycle libraries to 2.11.0
- [x] `ZmanimViewModel`: prepares the data for the screen
- [x] "Today" is today in the **city's** time zone

## 📋 Zmanim screen
- [x] Header: title, city, date
- [x] Hebrew date the English Jewish way: **10 Kislev 5787** (Hebrew letters come with the Hebrew version)
- [x] List of names + times
- [x] Tap a row → its explanation opens
- [x] **Safe rounding**: "latest" times round down, "earliest" times round up
- [x] 12-hour / 24-hour, following my choice (or the phone's setting)
- [x] Names in **plain English** ("Candle lighting", "Shabbat ends", "Midday (Chatzot)")
- [x] Main zmanim only, with a **"Show all zmanim"** button
- [x] The app remembers "show all"
- [x] **City picker**: tap the city name to choose another city (Israel / Abroad groups)

## 🌐 World Clock
- [x] **26 cities** in 5 regions (Israel, America, Europe, Asia & Pacific, Africa)
- [x] Starts with New York and London
- [x] Your phone's time, big, at the top
- [x] Each city: its time + "Today, 7 hrs behind" (handles half hours, tomorrow/yesterday, daylight saving)
- [x] Updates by itself exactly when the minute changes
- [x] **+ button** → add a city, grouped by region
- [x] **Swipe left** to remove a city, with **Undo**
- [x] The app remembers your list and its order
- [x] Shared time format for all tabs (12h / 24h)

## ⏰ Alarms
How it works:
- Normal day: rings until you press **Stop** or **Snooze** (5 min)
- Shabbat / holiday (no-touch): rings for the **ring length** (30 sec by default) and stops by itself, no buttons, screen off
- **Snooze** (1 time by default, per alarm): on a normal day, how many times you can press Snooze; on Shabbat, how many times it rings again by itself, 5 minutes apart

Steps:
- [x] **1. Saving alarms**: Room database with an `Alarm` table (time, days, label, on/off, extra rings)
- [x] **2. Alarms list**: show alarms, on/off switch, swipe to delete with Undo
- [x] **3. Add / edit an alarm**: two flickable time axes, zmanim quick picks, days, label, extra rings
- [x] 12h / 24h switch for the whole app
- [x] Clean panel: Label, Sound, Ring length and Snooze rows, saved per alarm
- [ ] **Next: Edit mode** on the Alarms page: select many alarms and delete them together
- [ ] 4. Scheduling: AlarmManager, permissions, set again after restart
- [ ] 5. Normal ringing: sound + full screen with Stop and Snooze
- [ ] 6. Shabbat detection: "is it Shabbat or a holiday now?"
- [ ] 7. No-touch ringing: 30 seconds, stops by itself, extra rings
- [ ] 8. Manual no-touch switch + snooze length setting

## 🧪 Tests
- [x] Unit tests for times, Shabbat, holidays, 2nd day abroad, cities, saving, rounding and the main list
- [x] Unit tests for World Clock: time differences, daylight saving, saving the list, Undo
- [x] Emulator tests for the alarms database (add, edit, delete, sort, on/off, updating old databases)
- [x] Unit tests for the alarm panel and the zmanim quick picks

## 🔮 Later
- [ ] Setting to change the candle-lighting minutes
- [ ] GPS location
- [ ] Magen Avraham times
- [ ] Later "Shabbat ends" option (many communities wait longer)
- [ ] World Clock: drag to reorder cities
- [ ] Colors and theme
- [ ] Hebrew version (כניסת שבת, יציאת שבת…)
- [ ] Calendar tab

# My Week — Weekly Planner (v1.0.0)

Offline-first Android weekly planner & productivity app built from scratch with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, **DataStore Preferences**, **WorkManager**, **AlarmManager**, and **interactive two-way synced App Widgets**.

## Key Features
- **Weekly Planner (Saturday → Friday)**: 2-column grid (Sat|Sun, Mon|Tue, Wed|Thu, Fri|Empty Box) with completion counts, remaining count, completion percentage, week navigation, Today Only, and Show/Hide Completed.
- **Eisenhower Matrix**: 4 scrollable quadrants sharing the **single Room `tasks` table** (no duplicate records).
- **Interactive Widgets & Real-Time Two-Way Sync**:
  - **Weekly Widget** (`WeeklyWidgetProvider` + `WeeklyDayListService`) with per-day **scrollable `ListView`**, direct checkboxes, week navigation, and quick-add buttons.
  - **Eisenhower Widget** (`EisenhowerWidgetProvider` + `EisenhowerListService`) with 4 scrollable quadrants and direct checkboxes.
  - Centralized `WidgetSyncManager.notifyAllWidgets()` ensures any change made inside the app immediately updates both widgets, and any change made inside a widget immediately persists to Room and updates the app.
- **Full Bilingual Support**: English (`LTR`) and Arabic (`RTL`) with instant switching in Settings.
- **Themes**: System Default, Light, Dark, and **True Pure Black AMOLED (`#000000`)**.
- **22 Independent Feature Toggles** in Settings Control Center (turning off a feature hides its UI without deleting its data).
- **Offline Productivity Suite**: Quick Postpone, Quick Search, Recurring Tasks, Undo Delete (Snackbar + soft delete), Pin Tasks, Completion History, Monthly Calendar, Overdue Tasks, Statistics, Pomodoro Timer (persisted across navigation), App Lock (PIN), Local Automatic Backup (WorkManager), Manual JSON Backup/Restore, CSV & PDF Export (SAF), Local Notifications (`AlarmManager` + `BootReceiver`), and a Video Description section with a Copy button at the bottom of Settings.

## Build Instructions
```bash
cd /home/antigravity/MyWeek
gradle testDebugUnitTest assembleDebug --no-daemon
```
The built debug APK is located at:
`app/build/outputs/apk/debug/app-debug.apk` (also copied to `MyWeek.apk` in the project root after build).

## Android Launcher Note on Widget Scrolling
Both widgets use native `RemoteViews` + `RemoteViewsService` (`ListView`), which is the standard Android mechanism for vertical scrolling inside home screen widgets. Actual scrolling smoothness and nested container gestures depend on the device's Android launcher implementation.

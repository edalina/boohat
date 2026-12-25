# Boohat

A simple, free, offline workout logger for Android, made for a small gym community.
It uses a dark theme with a bold orange accent, and its logo is an angular skull wearing a loaded barbell as headphones. The Train screen title reads "Boo!hat": the white "!" doubles as the stem of the orange "h". Tagline: "Bones don't skip leg day."

## Features (0.2.0-beta)

- **Train tab:** start an empty workout, or create, edit and start your own routines. Each exercise in a routine can have planned warm-up sets as well as working sets.
- **Live workout:**
  - Log weight (kg) and reps for each set. Your numbers from last time appear next to each set.
  - Tick a set to complete it. If the boxes are empty, ticking reuses last time's numbers.
  - Add warm-up sets with **+ WARM-UP**, or tap a set number to switch it between warm-up and working. Warm-ups are labelled W and left out of volume, set counts and records.
  - A rest timer starts each time you tick a set. Each exercise can have its own rest time (or Off): tap the "Rest" chip under the exercise name, in a workout or in the routine editor. Otherwise the app default is used, and −15/+15 on a default rest changes the default.
  - When the rest ends the phone chimes (at media volume, like your music) and vibrates; both can be turned off in Settings.
  - The workout stays open if you leave the screen. An orange banner lets you get back to it.
- **History tab:** every finished workout with its time, volume and sets. Open one to see each set, save it as a routine, or delete it.
- **Import from other apps:** History → **IMPORT** reads a CSV export from another app (for example Hevy's "Export workouts"), shows a preview, then adds those workouts to your history. It happens entirely on the phone. Re-importing the same file skips workouts already there; unknown exercises are added as custom exercises. Rows without reps (cardio, timed sets) are skipped. If the file doesn't say whether weights are in kg or lb, you choose before importing.
- **Export:** Train → ⚙ Settings → **Export workouts** saves every finished workout as a CSV (same columns as Hevy's export) wherever you choose, for backups or moving phones. Boohat can import it again without duplicates.
- **Settings** (⚙ on the Train tab): default rest time, chime and vibrate when rest ends, keep the screen on during workouts, scroll to the next set, and the default weight unit.
- **kg or lb per exercise:** each exercise in a workout or routine has a kg / lb chip. New exercises start in the unit from Settings; changing that setting never touches existing routines or history. Weights are stored in kg and converted automatically, so switching never loses data.
- **Reps-only exercises:** custom exercises can be created as "Reps only" (bodyweight moves), and the built-in Push-up and Crunch work that way too. They have no weight box when logging.
- **Progressive overload** (double progression): each exercise has a rep range (default 8–12) and a weight increment (default 2.5 kg / 5 lb). In a workout, the weight and reps boxes show today's target as grey hints: one more rep per set until every set reaches the top of the range, then more weight and back to the bottom. Ticking a set with empty boxes logs the target. After 3 sessions stuck at the same weight it suggests a deload to about 90%. Tap the trend chip under an exercise (in a workout or routine) to see why and to change its range or increment; turn it off in Settings.
- **Replace an exercise:** in a workout, ⋮ → **Replace exercise**; in a routine, the ⇄ icon. The list opens with **Similar** exercises at the top (same movement first, such as dumbbell or machine versions, then related movements, then the same muscle group; ones you do most come first), with search and the full list below. In a workout the set count is kept but the numbers are cleared. Sets already ticked stay logged under the old exercise, and the rest move to the new one, placed just below it.
- **Muscles worked:** a body map (front and back) shaded by how much each muscle is worked, with points per muscle. Each working set gives 1 point to the main muscle and ½ to helpers (bench press: chest 1, front delts and triceps ½); warm-ups don't count. It shows in the routine editor (updating as you edit) and at the top of the Progress tab for the last 7 or 30 days, which also lists muscles not trained. Muscles are worked out from the exercise name, so custom exercises count too; if the name says nothing, the muscle group is used.
- **Share cards:** after finishing a workout (or from the share icon on any past workout), make a picture to share: take a photo, pick one from the gallery, or use a plain background. It shows the workout name, date, time, volume and sets, plus any new records (heaviest weight, best estimated 1RM, best volume, most reps for reps-only exercises) compared with everything you logged before. **Share** opens the phone's share menu; **Save** puts it in Pictures/Boohat. Photos stay on the phone; Boohat needs no camera or storage permission on Android 10 and newer.
- **Themes and accent colours:** Train → ⚙ Settings → Appearance. Theme: Dark (the original), Light (warm off-white) or Phone (follows the phone's dark mode). Accent colour: Orange, Toxic green, Electric violet, Ice cyan or Black & white (no colour), used for buttons, highlights, the logo's barbell and share cards. The app icon stays orange; share cards are always dark.
- **Calorie tracker** (optional; turn on **Calorie tracker** in Settings to get a Food tab):
  - Log saved foods, saved meals or a quick calorie number, in half servings or any typed amount. Protein, carbs and fat are optional. Editing a food never changes days already logged.
  - Shows calories left and macros against your daily goal. Going over fills the bar, adds a red part at its end and shows a warning.
  - **Goal planner** (target icon): suggests daily calories and macros to lose weight, gain weight or gain muscle, using the Mifflin-St Jeor formula, your activity and a pace. **Autofill** takes your weight from the weight log and your activity from recent workouts. It's for adults, never suggests very low calories or a target below the healthy range, and you can set your own numbers instead.
  - **Weight and trends** (chart icon): body-weight log and chart, and average calories and protein over 7 or 30 days. Today and days with nothing logged aren't counted.
  - Settings → **Export food diary** / **Import food diary** backs up foods, meals, logged days and weights as a CSV file.
- **Progress tab:** for each exercise you've logged:
  - Records: heaviest weight, best estimated 1RM, most reps and best session volume.
  - A chart of estimated 1RM, heaviest weight, volume or reps over time.
  - Your full history for that exercise.
- **Exercise library:** about 95 common exercises, plus any custom exercises you add.
- **Private:** everything is stored on the phone. There are no accounts, internet access, ads or tracking, and Android's cloud backup is turned off for Boohat. Use Export to keep a copy.

## Project layout

```
app/src/main/java/com/boohat/app/
  BooHatApp.kt          app-wide objects (database, rest timer, ordered DB writes)
  MainActivity.kt       entry point
  RestTimer.kt          rest timer + vibration
  data/                 Room database: tables, queries, starter exercises
  ui/                   Jetpack Compose screens
  ui/theme/Theme.kt     colours, type, shapes. Change the look here.
```

## Build the APK

1. Install **Android Studio** (free) from developer.android.com/studio. It includes Java and the Android SDK.
2. In Android Studio, choose **File → Open** and select this `BooHat` folder.
   Wait for "Gradle sync" to finish. The first sync downloads its tools and takes a few minutes.
3. In **Build → Select Build Variant**, set `:app` to **release**. It is much smaller and smoother than debug.
4. Choose **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
5. The APK is written to `app/build/outputs/apk/release/app-release.apk`. Rename it to `Boohat-0.2.0-beta-with-calorie-tracker.apk` before sharing.

To try it on your own phone first:

1. Turn on **Developer options → USB debugging**.
2. Plug the phone in.
3. Press the green ▶ Run button in Android Studio.

## Sharing with your gym

- Send the APK file through Messenger, Telegram, Google Drive or similar.
- When opening it, each person has to allow **Install unknown apps** for the app they opened it from, such as Files or Chrome.
- **Updates:** Android only installs an update over an existing copy if both were signed with the same key.
  - Both the debug and release APKs are signed with a debug key that lives on the computer that built them.
  - Always build updates on the same PC, or set up a release keystore (Build → Generate Signed Bundle / APK) and keep that file safe.
- **Data:** all data lives on each phone. Uninstalling the app deletes it.

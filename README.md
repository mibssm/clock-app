# Minimal Analog Clock — Android Home-Screen Widget

A zero-bloat, transparent analog clock widget for Android (Android 12 / API 31+) displaying **only** the hour, minute, and second hands directly over your home-screen wallpaper.

## Features
- **Pure Minimalism:** No clock face, no dial circle, no numbers, no tick marks, no border, and no background.
- **Zero-Battery Real-Time Rendering:** Powered natively by Android's `AnalogClock` `RemoteViews` engine inside the launcher process—no background services, wake locks, or alarm loops.
- **Automatic Time Sync:** Synchronizes directly with system time, timezone changes, manual clock adjustments, and reboots with zero internet permissions.
- **Distortion-Free Resizing:** Scales proportionally across any launcher grid size (`1x1` up to `6x6`) while staying centered.
- **Full Hand Customization:** Independently customize colors, thickness, length, counterweight tail, and overall scale with instant live updates to existing home-screen widgets.

## How to Build & Download APK via GitHub Actions (Free)
1. Push this repository to GitHub (`main` branch).
2. Open the **Actions** tab in your GitHub repository.
3. Click the latest **Build Android Debug APK** workflow run.
4. Scroll to **Artifacts** and download **`MinimalAnalogClock-debug`**.
5. Extract the ZIP file to get `app-debug.apk`.

## Installing on Your Android Phone
1. Transfer `app-debug.apk` to your Android phone (or download it directly in your phone's browser).
2. Tap the APK file in your **Files** app.
3. If prompted, tap **Settings** and enable **Allow from this source** for your browser or file manager.
4. Tap **Install**, then **Open**.
5. Tap **Add Widget** in the app—or long-press your home screen → **Widgets** → **Minimal Analog Clock**—and resize freely.

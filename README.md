# AiMonitor

Minimal Android floating performance monitor. No root or Shizuku required.

## Build APK with GitHub Actions
1. Create a GitHub repository and upload the contents of this project.
2. Commit to the `main` branch, or open **Actions → Build AiMonitor APK → Run workflow**.
3. Open the completed workflow run.
4. Download the `AiMonitor-debug-apk` artifact.
5. Extract the ZIP and install `app-debug.apk` on Android.

## First launch
Tap **เปิดหน้าต่างลอย**, allow "Display over other apps", then tap the button again if needed. Android 13+ may also ask for notification permission.

## Metrics and limitations
- Refresh rate: display refresh rate, not the game's measured FPS.
- Game FPS: explicitly marked unavailable. Regular Android apps cannot reliably read another app's actual rendered FPS without privileged/system-specific access.
- RAM: system memory usage.
- Battery temperature and level: Android battery status.
- Network: total device traffic rate; not a per-game rate and may include other apps.

This is a starter project. Some manufacturers may restrict foreground services or overlays with battery/background policies.

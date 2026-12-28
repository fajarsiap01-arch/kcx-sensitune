# SensiTune — Touch Sensitivity Booster

Tool sensitivitas touch X/Y 1–20x untuk game Android. Tanpa root — pakai Shizuku.

## Cara kerja

1. Shizuku user-service jalan di proses **shell uid 2000**
2. Service panggil `InputManager.injectInputEvent` via reflection
3. Overlay pad menangkap touch di area pad, scaling delta X/Y, inject balik ke game

## Prasyarat

- Android 11+ ARM64
- **Shizuku** aktif (Play Store atau rilis GitHub) — aktif via wireless ADB debug atau root
- Izin `SYSTEM_ALERT_WINDOW` (overlay)

## Build via GitHub Actions

1. Push repo → tab Actions → workflow `Build SensiTune` → Run.
2. Download artifact `sensitune-apk`.

## Install

```bash
adb install -r app-release.apk
adb shell pm grant com.kcx.sensitune android.permission.POST_NOTIFICATIONS
```

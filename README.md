# Universal Theme Studio

A cross-platform Material Design 3 + Liquid Glass personalization studio for **Android** and **Windows 10/11**, featuring live Liquid Glass blur & frosted opacity controls, a Custom Sound Pack Generator (WAV synthesis + audio file import), Shareable Theme Bundle ZIP packaging with PNG thumbnails, custom adaptive icon shape presets, Lock Screen & AOD studio, Live Procedural Wallpaper Maker, Theme Remix Lab, and Gemini AI Studio.

## Automatic Dual-Platform GitHub Releases (Android `.apk` + Windows `.exe`)

Every time you push changes to `main` (or `master`), GitHub Actions automatically builds and attaches both apps to your repository's rolling **Latest** GitHub Release:

1. **`UniversalThemeStudio-latest.apk`** — Installable Android app signed consistently so updates install cleanly over previous versions.
2. **`UniversalThemeStudio-Windows-x64.exe`** — Self-contained native Windows 10/11 GUI Companion (no runtime install needed) to open `.uts-bundle.zip`, `.uts.json`, and `.theme` exports, preview thumbnails, play bundled custom `.wav` sound packs, and apply themes directly to Windows.

### How to Download & Install

- **Android:** Open your repository's **Releases** page on your phone and tap **`UniversalThemeStudio-latest.apk`** to install.
- **Windows 10/11:** Download **`UniversalThemeStudio-Windows-x64.exe`** from the same **Releases** page and double-click to launch (click **More info → Run anyway** if SmartScreen prompts for an unsigned build).

### Manual Rebuild Anytime

1. Open the **Actions** tab in your GitHub repository.
2. Select **Auto Build & Update Latest GitHub Release**.
3. Click **Run workflow**.

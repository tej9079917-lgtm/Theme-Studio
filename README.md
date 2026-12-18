# Universal Theme Studio

An Android Material Design 3 + Liquid Glass personalization studio with automatic system light/dark/AMOLED theme sync, Material You dynamic color, Lock Screen & AOD studio, Live Procedural Wallpaper Maker, Theme Remix Lab, Soundscape & Haptics studio, Windows 10/11 `.theme` exporter, and Gemini AI Studio.

## Automatic GitHub Releases (No Manual Uploads Needed)

Every time you push changes to the `main` (or `master`) branch from AI Studio, GitHub Actions automatically:

1. Compiles the latest Android app in the cloud.
2. Packages an installable APK (`UniversalThemeStudio-latest.apk`) with consistent signing so updates install cleanly over previous versions.
3. Updates your repository's single rolling **Latest** GitHub Release with fresh release notes and the newest APK.

### How to Download & Install on Your Phone

1. Push your changes to GitHub from AI Studio.
2. Wait 2–4 minutes for the green checkmark in your repository's **Actions** tab.
3. Open your repository's **Releases** page on your Android phone and tap **`UniversalThemeStudio-latest.apk`** to download and install.

### Manual Rebuild Anytime

You can also trigger a fresh release without pushing code:

1. Open the **Actions** tab in your GitHub repository.
2. Select **Auto Build & Update Latest GitHub Release**.
3. Click **Run workflow**.

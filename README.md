# ChessVisionAndroid

## Build the APK with GitHub Actions

The project files must be in the repository root:
- `settings.gradle.kts`
- `build.gradle.kts`
- `app/`
- `.github/workflows/blank.yml`

Commit the files to the `main` branch. Open **Actions**, select **Build ChessVision Android APK**, open the successful run, then download **ChessVision-debug-apk** from Artifacts.

## Enable the floating screenshot button

1. Open Chess Vision.
2. Tap **Фаъол кардани тугмаи Screenshot**.
3. Allow **Display over other apps** in Android settings.
4. Return to Chess Vision and tap the activation button again if Android did not return automatically.
5. Approve Android's screen-capture prompt.
6. The floating camera button should appear.

Screenshots are stored in the app-specific `screenshots` folder.

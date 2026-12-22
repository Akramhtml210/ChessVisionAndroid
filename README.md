# ChessVisionAndroid + Gemini (live overlay)

## Build
The APK is built from `ChessVisionAndroid-Gemini-Complete.zip`; that archive is the build source of truth. Add a GitHub Actions repository secret named `GEMINI_API_KEY`, then push to `main` or run the **Build Android APK** workflow manually. Download `ChessVision-Gemini-debug.apk` from the workflow run's Artifacts section.

## Use
1. Install the generated debug APK.
2. Open Chess Vision, grant overlay permission, allow notifications if desired, and approve the Android screen-capture dialog.
3. Switch to your chess game.
4. Tap the floating 📷 button. The app captures the screen, sends the image to Gemini, and shows the suggested best move in a floating result panel over the game. You do not need to return to Chess Vision to analyze.

The result panel can be closed with its button; the camera button remains available for the next position. Screenshots are saved in private app storage. Internet is required.

## Security
The API key is supplied through the `GEMINI_API_KEY` Actions secret and is never stored in the repository source, but this direct-to-Gemini Android design embeds it in the APK at build time. Anyone who obtains and analyzes the APK may extract it. A backend proxy is required to keep the key genuinely secret; until one is configured, keep the APK private, restrict the Gemini API key where possible, and set billing/quota limits.

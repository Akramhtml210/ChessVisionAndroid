# ChessVisionAndroid + Gemini (live overlay)

## Build
Add a GitHub Actions repository secret named `GEMINI_API_KEY`, then push to `main`.

## Use
1. Install the generated debug APK.
2. Open Chess Vision and grant overlay permission and screen-capture permission.
3. Switch to your chess game.
4. Tap the floating 📷 button. The app captures the screen, sends the image to Gemini, and shows the suggested best move in a floating result panel over the game. You do not need to return to Chess Vision to analyze.

The result panel can be closed with its button; the camera button remains available for the next position. Internet is required.

## Security
The API key is compiled into the APK by this workflow. Anyone who obtains and analyzes the APK may extract it. Keep the APK private, restrict the Gemini API key where possible, and set billing/quota limits.

# ChessVisionAndroid + Gemini

## Build
Add a GitHub Actions repository secret named `GEMINI_API_KEY`, then push to `main` or run the workflow manually. The workflow injects the key into BuildConfig during APK build.

## Use
1. Install the generated debug APK.
2. Grant overlay and screen-capture permissions.
3. Open a chess game and press the floating camera button.
4. Return to Chess Vision and press “Таҳлили скриншот бо Gemini”.

The app sends the latest screenshot to the Gemini API over HTTPS. Internet access is required.

## Security note
A key embedded in an Android APK can be extracted by someone who obtains and analyzes the APK. For stronger protection, proxy Gemini requests through a backend and keep the key only on that backend. Restrict API usage and set billing/quota limits.

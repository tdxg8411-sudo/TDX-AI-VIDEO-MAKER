# TDX AI Video Maker

Android app built with Kotlin and Jetpack Compose.

## Video generation integration

The Android app now calls the public Action Editor Studio Gradio API directly:

- Space: `actioneditor/action-editor-studio`
- Start: `POST /gradio_api/call/start` with `["video", params]`
- Step: `POST /gradio_api/call/step` with the returned job ID; the app repeats this until the job finishes or pauses.
- Result: downloads the returned MP4 into the phone's Movies/TDX folder (Android 10+) or the app's Movies folder on older Android versions.
- Model: the studio's Fast Wan 2.2 TI2V option; portrait 480p.
- Each request has a 2-minute GPU budget to avoid unexpectedly consuming the whole daily free allowance.

The Hugging Face token field is optional. Without a token, the Space may allow limited shared anonymous GPU time. If the user supplies a Hugging Face **Read** token, the app sends it directly to Hugging Face over HTTPS for that session. It is held only in app memory, is not stored in preferences, is not sent to the TDX Worker, and must never be pasted into chat or committed to source control.

## Free-only policy and limitations

- Paid AI inference APIs are not used.
- Hugging Face ZeroGPU usage is limited; free-account quota is currently documented as 5 GPU minutes/day and anonymous shared use as 2 GPU minutes/day. Queue availability and actual output duration depend on the service.
- This is not unlimited free generation. The 2-minute per-job budget may stop a longer requested video before the selected duration is complete.
- A public provider integration is not considered fully verified until a real MP4 is generated and downloaded on a device. The current app code implements the API flow, but an end-to-end runtime test still needs to be performed on an Android phone with network access and available GPU quota.
- The legacy Cloudflare Worker remains a health/status endpoint only. It does not proxy video generation and does not receive the Hugging Face token.

## Build

GitHub Actions builds a debug APK and uploads it as the `TDX-AI-VIDEO-MAKER-debug-APK` artifact. A debug APK is for testing and is not a production-signed release.

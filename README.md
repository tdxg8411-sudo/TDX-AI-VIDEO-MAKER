# TDX AI Video Maker

Android app built with Kotlin and Jetpack Compose.

## Current verified status

- The Android app includes TDX branding, a video-idea text field, and a live backend health check.
- The Cloudflare Worker health endpoint reports service status.
- Paid AI provider calls are disabled. The Worker does not use a paid inference endpoint.
- No verified free text-to-video or image-to-video provider is connected.
- Real video generation, image upload, MP4 export, multi-scene movie rendering, progress tracking, and generation history are **not available yet**.
- The app does not ask for a Hugging Face token or an app access code for the health check.
- The Android app now includes a clearly labelled link that opens the public Action Editor Studio in the browser; this is an external service, not an embedded TDX generation API.

## Free-only policy

There is no promise of unlimited free cloud video generation. GPU inference consumes compute resources and free quotas can be limited. A public demo is not considered an integration until its API has been verified and a real MP4 has been generated end-to-end. The external Action Editor Studio advertises ZeroGPU-based video tools; its free account quota is currently documented as 5 GPU minutes per day, while unauthenticated shared use is 2 minutes. The actual video duration can be shorter than GPU runtime, and queue availability can vary. TDX does not pass a token or initiate billing. Do not add a paid provider or billing-enabled token without explicit approval.

## Backend

- Health check: `GET /health`
- Generation endpoint: `POST /v1/generations` currently returns `503 FREE_PROVIDER_NOT_READY` intentionally.
- Provider credentials must never be embedded in the APK or committed to this repository.

## Build

GitHub Actions builds a debug APK and uploads it as the `TDX-AI-VIDEO-MAKER-debug-APK` artifact. A debug APK is for testing and is not a production-signed release.

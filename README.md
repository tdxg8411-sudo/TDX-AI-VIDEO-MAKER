# TDX AI Video Maker

Android app built with Kotlin and Jetpack Compose.

## Current app status

The current APK is a **starter UI**, not a functioning AI video generator. It does not yet submit generation jobs, upload reference photos, render movies, or download MP4 files. Do not treat a prepared prompt or movie plan as a generated video.

## Planned architecture

- Android app communicates only with a HTTPS backend.
- Provider credentials (for example, a Hugging Face Inference Providers token) stay in backend secrets. Never place them in the APK, source code, or a public repository.
- Backend accepts text-to-video and image-to-video jobs and returns a job ID.
- Android polls job status and displays progress.
- Completed jobs return a downloadable MP4 URL.
- Long movies are split into short scenes, generated individually, then assembled by a server-side media pipeline. A provider's single-clip duration and resolution limits still apply.

## Backend API contract

See [backend/API_CONTRACT.md](backend/API_CONTRACT.md) for the proposed HTTPS interface. The app must not claim that a video exists until the backend reports a completed job and supplies a valid MP4 URL.

## Provider and cost

Video generation is not guaranteed to be free or unlimited. Hugging Face's official Inference Providers guide requires available credits and says video generation can take 30 seconds to several minutes. Check current model availability, pricing, resolution, duration, and commercial-use terms before selecting a provider:
https://huggingface.co/docs/inference-providers/guides/text-to-video

## Build

GitHub Actions builds a debug APK and uploads it as the `TDX-AI-VIDEO-MAKER-debug-APK` artifact.

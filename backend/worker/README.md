# TDX AI Video API (Cloudflare Worker)

This is a separate Worker for the TDX AI Video Maker. **Do not replace the existing `td-x-ai-openai` Worker.**

## What it currently supports

- `GET /health`: checks whether the two server secrets are configured.
- `POST /v1/generations` with JSON `{"prompt":"..."}`: text-to-video MP4.
- `POST /v1/generations` with multipart fields `prompt` and `image`: image-to-video MP4.

The Worker calls Hugging Face Inference Providers through the official JavaScript SDK. The current model/provider pair is Wan2.2 TI2V-5B / Fal for text-to-video and Wan2.2 I2V-A14B / Fal for image-to-video. Availability and billing depend on the Hugging Face account and provider. This first version is a synchronous single-clip API, not yet a queued long-movie renderer.

## Deploy as a NEW Worker

From this folder:

```bash
npm install
npx wrangler login
npx wrangler secret put HF_TOKEN
npx wrangler secret put APP_ACCESS_CODE
npm run deploy
```

- For `HF_TOKEN`, paste the Hugging Face token only into the terminal's secret prompt.
- For `APP_ACCESS_CODE`, create a separate long random password. It is the app-to-server access code; do not reuse your Hugging Face token.
- Never commit either value to GitHub or put `HF_TOKEN` in the Android app.
- The Worker name in `wrangler.toml` is `tdx-ai-video-api`; it must be deployed separately from `td-x-ai-openai`.

## Test

```bash
curl https://YOUR-WORKER.workers.dev/health
curl -X POST https://YOUR-WORKER.workers.dev/v1/generations \
  -H "Authorization: Bearer YOUR_APP_ACCESS_CODE" \
  -H "Content-Type: application/json" \
  -d '{"prompt":"A cinematic aerial shot over a green mountain valley at sunrise"}' \
  --output tdx-test.mp4
```

A successful generation returns MP4 bytes. Provider calls may take 30 seconds to several minutes and consume paid Inference Provider credits. Do a small test before any large batch.

## Not yet implemented

- Android app wiring and secure user sign-in.
- Persistent job queue, progress polling, cancellation, private video storage, and download history.
- Multi-scene movie assembly and audio pipeline.
- Per-user quotas and billing controls.

Do not advertise these features as working until they are implemented and tested end-to-end.

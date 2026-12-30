# TDX AI Video Maker — Backend API contract (proposal)

All endpoints must use HTTPS. The Android app must never contain provider API keys.

## Authentication

The backend should issue a short-lived user/session token. Android sends it as:
`Authorization: Bearer <app-session-token>`

Provider credentials belong only in server-side environment secrets (for example `HF_TOKEN`).

## Create a generation job

`POST /v1/generations`

JSON body:
```json
{
  "mode": "text-to-video",
  "prompt": "A cinematic view of a futuristic city at sunrise",
  "quality": "1080p",
  "duration_seconds": 8,
  "project_id": null,
  "scene_index": 0
}
```

For image-to-video, use multipart/form-data with fields `prompt`, `quality`, `duration_seconds`, and file field `image`; the backend validates type and size before storing it.

Response:
```json
{
  "job_id": "job_123",
  "status": "queued",
  "progress": 0
}
```

## Check job status

`GET /v1/generations/{job_id}`

Response:
```json
{
  "job_id": "job_123",
  "status": "queued|running|succeeded|failed",
  "progress": 0,
  "video_url": null,
  "error": null
}
```

Only `succeeded` jobs may include a valid HTTPS `video_url`. The backend must report truthful progress; do not fabricate percentages.

## Long movie projects

- `POST /v1/projects` creates a movie project and returns `project_id`.
- `POST /v1/projects/{project_id}/scenes` adds an ordered scene with prompt and optional reference image.
- `POST /v1/projects/{project_id}/render` queues scene generation and server-side assembly.
- `GET /v1/projects/{project_id}` returns scene states, aggregate progress, and the final MP4 URL when ready.

The backend must queue work rather than keep an Android request open for the full render. Scene durations, resolution, audio, and total movie length are subject to the selected provider and media pipeline.

## Required backend safeguards

- Rate limits, per-user quotas, request validation, upload limits, and job cancellation.
- Private object storage and expiring download links.
- Provider errors and usage/cost reporting.
- No hard-coded secrets, no public unauthenticated render endpoint.
- Confirm model licensing and commercial-use rights before enabling monetized use.

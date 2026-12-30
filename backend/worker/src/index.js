import { InferenceClient } from "@huggingface/inference";

const JSON_HEADERS = {
  "content-type": "application/json; charset=utf-8",
  "cache-control": "no-store",
};

function json(data, status = 200) {
  return new Response(JSON.stringify(data), { status, headers: JSON_HEADERS });
}

function corsHeaders(origin) {
  return {
    "access-control-allow-origin": origin || "*",
    "access-control-allow-methods": "GET, POST, OPTIONS",
    "access-control-allow-headers": "Content-Type, Authorization",
    "access-control-max-age": "86400",
    "vary": "Origin",
  };
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const origin = request.headers.get("Origin") || "*";
    const cors = corsHeaders(origin);

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: cors });
    }

    if (url.pathname === "/health" && request.method === "GET") {
      return new Response(JSON.stringify({
        ok: true,
        service: "TDX AI Video API",
        providerConfigured: Boolean(env.HF_TOKEN),
        accessCodeConfigured: Boolean(env.APP_ACCESS_CODE),
      }), { headers: { ...JSON_HEADERS, ...cors } });
    }

    if (url.pathname !== "/v1/generations" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Not found" }), {
        status: 404, headers: { ...JSON_HEADERS, ...cors },
      });
    }

    if (!env.HF_TOKEN || !env.APP_ACCESS_CODE) {
      return new Response(JSON.stringify({ error: "Server setup incomplete. Configure HF_TOKEN and APP_ACCESS_CODE." }), {
        status: 503, headers: { ...JSON_HEADERS, ...cors },
      });
    }

    const auth = request.headers.get("Authorization") || "";
    if (auth !== `Bearer ${env.APP_ACCESS_CODE}`) {
      return new Response(JSON.stringify({ error: "Unauthorized" }), {
        status: 401, headers: { ...JSON_HEADERS, ...cors },
      });
    }

    try {
      const client = new InferenceClient(env.HF_TOKEN);
      const contentType = request.headers.get("Content-Type") || "";
      let prompt = "";
      let video;

      if (contentType.includes("multipart/form-data")) {
        const form = await request.formData();
        prompt = String(form.get("prompt") || "").trim();
        const image = form.get("image");
        if (!(image instanceof File) || !image.type.startsWith("image/")) {
          return new Response(JSON.stringify({ error: "Upload one valid image file." }), {
            status: 400, headers: { ...JSON_HEADERS, ...cors },
          });
        }
        if (image.size > 10 * 1024 * 1024) {
          return new Response(JSON.stringify({ error: "Image must be 10 MB or smaller." }), {
            status: 413, headers: { ...JSON_HEADERS, ...cors },
          });
        }
        if (!prompt) prompt = "Animate this image naturally with cinematic camera movement.";
        video = await client.imageToVideo({
          image,
          prompt,
          model: "Wan-AI/Wan2.2-I2V-A14B",
          provider: "fal-ai",
        });
      } else {
        const body = await request.json();
        prompt = String(body.prompt || "").trim();
        if (!prompt) {
          return new Response(JSON.stringify({ error: "Prompt is required." }), {
            status: 400, headers: { ...JSON_HEADERS, ...cors },
          });
        }
        if (prompt.length > 2000) {
          return new Response(JSON.stringify({ error: "Prompt is too long (max 2000 characters)." }), {
            status: 400, headers: { ...JSON_HEADERS, ...cors },
          });
        }
        video = await client.textToVideo({
          inputs: prompt,
          model: "Wan-AI/Wan2.2-TI2V-5B",
          provider: "fal-ai",
        });
      }

      const bytes = await video.arrayBuffer();
      return new Response(bytes, {
        status: 200,
        headers: {
          ...cors,
          "content-type": "video/mp4",
          "content-disposition": 'attachment; filename="tdx-generated-video.mp4"',
          "cache-control": "no-store",
        },
      });
    } catch (error) {
      return new Response(JSON.stringify({
        error: "Video generation failed",
        detail: String(error?.message || error).slice(0, 500),
      }), { status: 502, headers: { ...JSON_HEADERS, ...cors } });
    }
  },
};

const JSON_HEADERS = {
  "content-type": "application/json; charset=utf-8",
  "cache-control": "no-store",
};

function json(data, status = 200, cors = {}) {
  return new Response(JSON.stringify(data), { status, headers: { ...JSON_HEADERS, ...cors } });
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
  async fetch(request) {
    const url = new URL(request.url);
    const cors = corsHeaders(request.headers.get("Origin") || "*");

    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });

    if (url.pathname === "/health" && request.method === "GET") {
      return json({
        ok: true,
        service: "TDX AI Video API",
        mode: "free-only",
        generationEnabled: false,
        paidProviderDisabled: true,
        freeProviderConfigured: false,
        textToVideoReady: false,
        imageToVideoReady: false,
        mp4ExportReady: false,
        unlimitedFree: false,
        message: "Service is online. No verified free video provider is configured. Paid AI calls are disabled.",
      }, 200, cors);
    }

    if (url.pathname === "/v1/generations" && request.method === "POST") {
      return json({
        error: "FREE_PROVIDER_NOT_READY",
        message: "A verified free AI video provider is not configured. No paid API was called and no charge was made.",
      }, 503, cors);
    }

    return json({ error: "Not found" }, 404, cors);
  },
};

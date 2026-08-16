const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

export async function POST(request: Request) {
  const body = await request.text();
  try {
    const res = await fetch(`${API_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body,
      cache: "no-store",
    });
    return new Response(await res.text(), {
      status: res.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return new Response(JSON.stringify({ error: "back-end inacessível" }), {
      status: 502,
      headers: { "Content-Type": "application/json" },
    });
  }
}

import { revalidarPaginasDeConteudo } from "@/lib/revalidate";

const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// Reencaminha para o back-end preservando o Authorization. O token vive no browser
// (sessionStorage) e é enviado a cada pedido — nunca é guardado no servidor Next.
async function forward(request: Request, path: string[], method: string) {
  const auth = request.headers.get("authorization");
  const body = method === "GET" ? undefined : await request.text();

  try {
    const res = await fetch(`${API_URL}/admin/${path.join("/")}`, {
      method,
      headers: {
        "Content-Type": "application/json",
        ...(auth ? { Authorization: auth } : {}),
      },
      body,
      cache: "no-store",
    });
    const text = await res.text();

    // Guardar sem revalidar deixa o site a mostrar o conteudo antigo durante minutos, e
    // quem esta a testar conclui que a gravacao falhou. Quem revalida e esta rota, no
    // servidor: o REVALIDATE_SECRET nunca vai ao browser.
    if (res.ok && method !== "GET") {
      revalidarPaginasDeConteudo();
    }

    return new Response(text || null, {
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

export async function GET(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "GET");
}

export async function PATCH(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "PATCH");
}

export async function POST(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "POST");
}

export async function DELETE(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "DELETE");
}

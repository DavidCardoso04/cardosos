const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// O browser não conhece o endereço interno do Spring — mesma razão das rotas de
// contacto e admin. Devolve o estado tal como veio para o ChatDock poder distinguir
// 429 (limite) de 503 (modelo em baixo) e mostrar a mensagem certa.
export async function POST(request: Request) {
  const body = await request.text();

  try {
    const res = await fetch(`${API_URL}/chat`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        // Preserva o IP de quem pergunta, senão o limite por IP do back-end via
        // todos os pedidos como vindos do servidor Next e limitava toda a gente junta.
        "X-Forwarded-For": request.headers.get("x-forwarded-for") ?? "",
      },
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

const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// O browser não pode conhecer o endereço interno do Spring — mesma razão da rota de
// system-status (Semana 3). Devolve o estado tal como veio, para o formulário poder
// distinguir 429 (limite) de 400 (validação) e de 502 (back-end em baixo).
export async function POST(request: Request) {
  const body = await request.text();

  try {
    const res = await fetch(`${API_URL}/contact`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        // Preserva o IP de quem submeteu, senão o rate limiting do back-end vê todos
        // os pedidos como vindos do servidor Next e limita toda a gente de uma vez.
        "X-Forwarded-For": request.headers.get("x-forwarded-for") ?? "",
        "User-Agent": request.headers.get("user-agent") ?? "",
      },
      body,
      cache: "no-store",
    });
    return new Response(null, { status: res.status });
  } catch {
    return new Response(null, { status: 502 });
  }
}

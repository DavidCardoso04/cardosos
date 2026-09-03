/**
 * O unico caminho do browser para o back-end.
 *
 * O browser nao conhece o endereco interno do Spring; as rotas em app/api/proxy sao a
 * porta. Ate 2026-09-03 cada uma tinha a sua copia deste codigo, e as copias ja
 * divergiam: o login nao mandava o IP (o rate limit via todas as tentativas como vindas
 * do servidor Next), o contacto respondia sem corpo e os outros com JSON, e nenhuma
 * limitava o tamanho do que aceitava reencaminhar.
 */

export const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

/**
 * 16 KB chega para qualquer formulario deste site (a mensagem de contacto tem 4000
 * caracteres no maximo; o excerto de codigo do admin, 4000). Sem limite, o Next lia
 * para memoria o que quer que lhe mandassem antes de o Spring o recusar.
 */
const LIMITE_CORPO_BYTES = 16 * 1024;

const JSON_HEADERS = { "Content-Type": "application/json" };

type Opcoes = {
  method?: "GET" | "POST" | "PATCH" | "DELETE";
  /** Reencaminhar o Authorization do browser (painel de administracao). */
  comAutorizacao?: boolean;
  /** Corre depois de uma resposta 2xx — o proxy do admin revalida o site aqui. */
  aoSucesso?: () => void;
};

function erro(status: number, mensagem: string): Response {
  return new Response(JSON.stringify({ error: mensagem }), { status, headers: JSON_HEADERS });
}

/**
 * Reencaminha `request` para `${API_URL}${caminho}` e devolve a resposta tal como veio
 * — estado e corpo — para o cliente distinguir 429 de 400 de 502.
 *
 * O IP e o User-Agent vao sempre: sem eles o back-end via todos os pedidos como vindos
 * do servidor Next e limitava toda a gente de uma vez. Atras do Caddy o X-Forwarded-For
 * ja traz o IP real; em desenvolvimento o proprio Next o preenche com o remoteAddress.
 */
export async function forwardToBackend(request: Request, caminho: string, opcoes: Opcoes = {}): Promise<Response> {
  const method = opcoes.method ?? "POST";

  let body: string | undefined;
  if (method !== "GET") {
    const anunciado = Number(request.headers.get("content-length") ?? 0);
    if (anunciado > LIMITE_CORPO_BYTES) {
      return erro(413, "pedido demasiado grande");
    }
    body = await request.text();
    // O content-length pode faltar (chunked) ou mentir; o que conta e o que se leu.
    if (body.length > LIMITE_CORPO_BYTES) {
      return erro(413, "pedido demasiado grande");
    }
  }

  const headers: Record<string, string> = {
    ...JSON_HEADERS,
    "X-Forwarded-For": request.headers.get("x-forwarded-for") ?? "",
    "User-Agent": request.headers.get("user-agent") ?? "",
  };
  if (opcoes.comAutorizacao) {
    const auth = request.headers.get("authorization");
    if (auth) headers.Authorization = auth;
  }

  try {
    const res = await fetch(`${API_URL}${caminho}`, { method, headers, body, cache: "no-store" });
    const text = await res.text();
    if (res.ok) {
      opcoes.aoSucesso?.();
    }
    return new Response(text || null, {
      status: res.status,
      // Os erros do Spring vem em application/problem+json; preservar o tipo e o que
      // permite ao ChatDock ler o `detail` do 429.
      headers: { "Content-Type": res.headers.get("content-type") ?? "application/json" },
    });
  } catch {
    return erro(502, "back-end inacessível");
  }
}

/**
 * Um segmento de URL que pode ir tal como esta para dentro de um caminho do back-end:
 * slugs, UUIDs, nomes de fonte. Recusa `..`, `?`, `#`, `%` e tudo o que pudesse sair de
 * `/admin/` ou acrescentar query string ao pedido interno.
 */
export function segmentoSeguro(segmento: string): boolean {
  return /^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$/.test(segmento) && !segmento.includes("..");
}

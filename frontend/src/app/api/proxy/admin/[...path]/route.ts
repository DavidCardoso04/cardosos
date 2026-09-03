import { forwardToBackend, segmentoSeguro } from "@/lib/api/proxy";
import { revalidarPaginasDeConteudo } from "@/lib/revalidate";

type Params = { params: Promise<{ path: string[] }> };

// Reencaminha para o back-end preservando o Authorization. O token vive no browser
// (sessionStorage) e é enviado a cada pedido — nunca é guardado no servidor Next.
async function forward(request: Request, { params }: Params, method: "GET" | "POST" | "PATCH" | "DELETE") {
  const { path } = await params;
  // Sem isto, um segmento `..` ou `%3F` colado ao URL interno saía de /admin/.
  if (path.length === 0 || !path.every(segmentoSeguro)) {
    return Response.json({ error: "caminho inválido" }, { status: 400 });
  }

  return forwardToBackend(request, `/admin/${path.join("/")}`, {
    method,
    comAutorizacao: true,
    // Guardar sem revalidar deixa o site a mostrar o conteudo antigo durante minutos, e
    // quem esta a testar conclui que a gravacao falhou. Quem revalida e esta rota, no
    // servidor: o REVALIDATE_SECRET nunca vai ao browser.
    aoSucesso: method === "GET" ? undefined : revalidarPaginasDeConteudo,
  });
}

export const GET = (request: Request, ctx: Params) => forward(request, ctx, "GET");
export const POST = (request: Request, ctx: Params) => forward(request, ctx, "POST");
export const PATCH = (request: Request, ctx: Params) => forward(request, ctx, "PATCH");
export const DELETE = (request: Request, ctx: Params) => forward(request, ctx, "DELETE");

import { revalidarPaginasDeConteudo } from "@/lib/revalidate";

export async function POST(request: Request) {
  const segredo = process.env.REVALIDATE_SECRET;

  // Sem segredo configurado, a rota não existe na prática. Uma rota de invalidação
  // aberta é um convite a apagar a cache do site em ciclo.
  if (!segredo) {
    return Response.json({ error: "revalidação não configurada" }, { status: 503 });
  }
  if (request.headers.get("x-revalidate-secret") !== segredo) {
    return Response.json({ error: "não autorizado" }, { status: 401 });
  }

  const revalidadas = revalidarPaginasDeConteudo();
  return Response.json({ revalidated: true, paths: revalidadas, at: new Date().toISOString() });
}

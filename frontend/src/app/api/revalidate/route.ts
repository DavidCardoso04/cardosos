import { revalidatePath } from "next/cache";

// As páginas que dependem de dados sincronizados. A de detalhe leva "page" como tipo
// porque é uma rota dinâmica — sem isso o Next revalidaria só o layout.
const PAGINAS = ["/", "/projetos", "/experiencia", "/sobre"] as const;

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

  for (const pagina of PAGINAS) {
    revalidatePath(pagina);
  }
  revalidatePath("/projetos/[slug]", "page");

  return Response.json({ revalidated: true, at: new Date().toISOString() });
}

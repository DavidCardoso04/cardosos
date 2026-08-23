import { revalidatePath } from "next/cache";
import { LOCALES } from "@/lib/i18n/routing";

// As páginas que dependem de dados sincronizados, em cada língua. A de detalhe leva
// "page" como tipo porque é uma rota dinâmica — sem isso o Next revalidaria só o layout.
const ROTAS = ["", "/projetos", "/experiencia", "/sobre"] as const;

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

  const revalidadas: string[] = [];
  for (const locale of LOCALES) {
    for (const rota of ROTAS) {
      const caminho = `/${locale}${rota}`;
      revalidatePath(caminho);
      revalidadas.push(caminho);
    }
    revalidatePath(`/${locale}/projetos/[slug]`, "page");
  }

  return Response.json({ revalidated: true, paths: revalidadas, at: new Date().toISOString() });
}

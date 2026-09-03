import { revalidatePath } from "next/cache";
import { LOCALES } from "@/lib/i18n/routing";

// As páginas que dependem de dados sincronizados ou editados, em cada língua.
const ROTAS = ["", "/projetos", "/experiencia", "/sobre", "/contacto", "/este-site"] as const;

/**
 * Usada pela rota que o back-end chama depois de sincronizar e pelo proxy do painel
 * depois de uma edição. Sem isto, guardar no painel só se via no site até cinco minutos
 * depois — e quem está a testar conclui que a gravação falhou.
 *
 * @return os caminhos revalidados, para o corpo da resposta
 */
export function revalidarPaginasDeConteudo(): string[] {
  const revalidadas: string[] = [];
  for (const locale of LOCALES) {
    for (const rota of ROTAS) {
      const caminho = `/${locale}${rota}`;
      revalidatePath(caminho);
      revalidadas.push(caminho);
    }
    // "page" porque é rota dinâmica — sem isso o Next revalidaria só o layout.
    revalidatePath(`/${locale}/projetos/[slug]`, "page");
  }
  return revalidadas;
}

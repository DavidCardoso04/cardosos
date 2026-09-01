import { getProfile } from "@/lib/api/client";
import type { Profile } from "@/lib/api/types";

/**
 * Base pública do site, para quando o perfil não responder. O domínio próprio vive no
 * perfil desde 2026-08-31; esta constante é a queda, e é o que o `metadataBase` do Next
 * usa em build, quando pode não haver back-end nenhum.
 */
export const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL ?? "http://localhost:3000";

/** O perfil, ou null. Nenhuma página deve falhar por o back-end estar em baixo. */
export async function perfilParaSeo(locale: string): Promise<Profile | null> {
  const resultado = await getProfile(locale);
  return resultado.ok ? resultado.data : null;
}

/**
 * "Sobre — David Cardoso". Um sítio só: com cinco páginas a formatar isto à mão, o
 * travessão de uma delas acabava diferente e ninguém dava por isso.
 */
export function tituloDaPagina(seccao: string, perfil: Profile | null): string {
  const nome = perfil?.siteName ?? perfil?.ownerName;
  return nome ? `${seccao} — ${nome}` : seccao;
}

/** O domínio do perfil, com queda para a constante. */
export function baseDoSite(perfil: Profile | null): string {
  return perfil?.siteUrl ?? SITE_URL;
}

import type { Metadata } from "next";
import { getProfile } from "@/lib/api/client";
import type { Profile } from "@/lib/api/types";
import { DICTIONARY } from "@/lib/i18n/dictionary";
import { DEFAULT_LOCALE, LOCALES, isLocale } from "@/lib/i18n/routing";

/**
 * Base pública do site, para quando o perfil não responder. O domínio próprio vive no
 * perfil desde 2026-08-31; esta constante é a queda, e é o que o `metadataBase` do Next
 * usa em build, quando pode não haver back-end nenhum.
 */
// || e nao ??: em CI o build recebe NEXT_PUBLIC_SITE_URL= (vazio mas definido), porque
// o publish.yml passa uma variavel do repositorio que pode nao existir. O ?? aceitava o
// vazio, e o new URL("") do metadataBase rebentava o build inteiro.
export const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL || "http://localhost:3000";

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
  return perfil?.siteUrl || SITE_URL;
}

/**
 * canonical + hreflang de UMA página. Vivia no layout, e o Next não funde metadados em
 * profundidade: cada página que só definia `title` herdava `canonical: /pt` inteiro, e
 * /pt/sobre, /pt/projetos e /pt/experiencia diziam ao Google que eram duplicados da capa.
 * Agora cada página chama isto com o seu caminho.
 */
export function alternatesDaPagina(locale: string, caminho = ""): NonNullable<Metadata["alternates"]> {
  const idioma = isLocale(locale) ? locale : DEFAULT_LOCALE;
  return {
    canonical: `/${idioma}${caminho}`,
    languages: {
      ...Object.fromEntries(LOCALES.map((l) => [l, `/${l}${caminho}`])),
      "x-default": `/${DEFAULT_LOCALE}${caminho}`,
    },
  };
}

/**
 * Metadados de uma página interior: título com o nome do site + canonical/hreflang.
 * As quatro páginas faziam isto à mão, cada uma com a sua condicional de idioma.
 */
export async function metadadosDaPagina(
  locale: string,
  seccao: keyof (typeof DICTIONARY)["pt"]["pages"]["titles"],
  caminho: string,
): Promise<Metadata> {
  const idioma = isLocale(locale) ? locale : DEFAULT_LOCALE;
  const perfil = await perfilParaSeo(idioma);
  return {
    title: tituloDaPagina(DICTIONARY[idioma].pages.titles[seccao], perfil),
    alternates: alternatesDaPagina(idioma, caminho),
  };
}

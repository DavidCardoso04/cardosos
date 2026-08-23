export const LOCALES = ["pt", "en"] as const;
export type Locale = (typeof LOCALES)[number];
export const DEFAULT_LOCALE: Locale = "pt";

export function isLocale(value: string): value is Locale {
  return (LOCALES as readonly string[]).includes(value);
}

/**
 * "/projetos" + "en" → "/en/projetos". Um único sítio a decidir prefixos: espalhar
 * template strings pelos componentes é como se perde a língua a meio da navegação.
 * Deixa em paz o que já vem prefixado, âncoras e URLs externos.
 */
export function localizedPath(locale: Locale, path: string): string {
  if (!path.startsWith("/")) return path;
  if (LOCALES.some((l) => path === `/${l}` || path.startsWith(`/${l}/`))) return path;
  return path === "/" ? `/${locale}` : `/${locale}${path}`;
}

/** "/en/projetos" → "/projetos". Serve o seletor de língua: trocar de idioma tem de
 *  ficar na mesma página, não voltar à capa. */
export function stripLocale(pathname: string): string {
  const semLocale = pathname.replace(/^\/(pt|en)(?=\/|$)/, "");
  return semLocale === "" ? "/" : semLocale;
}

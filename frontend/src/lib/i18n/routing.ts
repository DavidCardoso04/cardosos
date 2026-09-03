export const LOCALES = ["pt", "en"] as const;
export type Locale = (typeof LOCALES)[number];
export const DEFAULT_LOCALE: Locale = "pt";

export function isLocale(value: string): value is Locale {
  return (LOCALES as readonly string[]).includes(value);
}

// Um so sitio a saber o que e "caminho com prefixo de lingua". Havia tres copias (aqui,
// no stripLocale como regex com pt|en escrito a mao, e no middleware).
const PREFIXO_DE_LOCALE = new RegExp(`^/(${LOCALES.join("|")})(?=/|$)`);

/** "/en/projetos" e "/en" tem prefixo; "/projetos" e "/english" nao. */
export function hasLocalePrefix(pathname: string): boolean {
  return PREFIXO_DE_LOCALE.test(pathname);
}

/**
 * "/projetos" + "en" → "/en/projetos". Um único sítio a decidir prefixos: espalhar
 * template strings pelos componentes é como se perde a língua a meio da navegação.
 * Deixa em paz o que já vem prefixado, âncoras e URLs externos.
 */
export function localizedPath(locale: Locale, path: string): string {
  if (!path.startsWith("/")) return path;
  if (hasLocalePrefix(path)) return path;
  return path === "/" ? `/${locale}` : `/${locale}${path}`;
}

/** "/en/projetos" → "/projetos". Serve o seletor de língua: trocar de idioma tem de
 *  ficar na mesma página, não voltar à capa. */
export function stripLocale(pathname: string): string {
  const semLocale = pathname.replace(PREFIXO_DE_LOCALE, "");
  return semLocale === "" ? "/" : semLocale;
}

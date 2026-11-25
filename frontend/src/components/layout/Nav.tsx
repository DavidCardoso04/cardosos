"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { stripLocale } from "@/lib/i18n/routing";
import { LocaleLink } from "./LocaleLink";
import { formatDuration } from "@/lib/utils/duration";

const LIGACAO =
  "font-body text-[12.5px] font-medium text-ink hover:text-accent min-[900px]:text-nav";

// null = a API não respondeu. Um 0 aqui seria uma afirmação falsa ("zero projetos",
// "zero experiência"); o travessão diz que não se sabe.
export function Nav({
  projectCount,
  experienceMonths,
  siteName,
}: {
  projectCount: number | null;
  experienceMonths: number | null;
  /** Do perfil. Sem ele o nav nao mostra nome nenhum — nao inventa um. */
  siteName: string | null;
  linkedinUrl: string | null;
}) {
  const { locale, t } = useLocale();
  const pathname = usePathname();
  const semLocale = stripLocale(pathname);
  const isHome = semLocale === "/";
  // O botão leva ao formulário no fim da capa, de qualquer página. Antes levava ao
  // LinkedIn, para fora do site, quando o formulário já estava ali.
  const contactoHref = `/${locale}#contacto`;
  const contactoClass =
    "flex shrink-0 items-center gap-2 rounded-pill bg-ink px-3.5 py-2 font-body text-[13px] font-medium text-paper hover:bg-accent min-[900px]:px-[18px] min-[900px]:py-[11px]";

  return (
    <>
      <a
        href="#conteudo"
        className="absolute left-[-9999px] top-2 z-[99] rounded-md bg-ink px-4 py-2.5 font-body text-[12px] font-medium text-paper focus:left-4"
      >
        {t.skip}
      </a>

      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-x-0 top-0 z-[1] h-[180px] bg-gradient-to-b from-ink/[0.09] to-transparent"
      />

      {/* Duas linhas no telemóvel de propósito: o wrap antigo partia PT|EN, links e o
          botão ao acaso. Em cima fica o masthead (nome + língua + contacto); em baixo
          o índice, como num cabeçalho impresso. A partir de 900px volta a ser uma linha. */}
      <nav className="relative z-[3] mx-auto flex w-full max-w-[1560px] flex-col gap-3 px-[clamp(20px,3.4vw,56px)] pt-[22px] min-[900px]:flex-row min-[900px]:items-center min-[900px]:gap-x-7">
        <div className="flex items-center gap-3 min-[900px]:contents">
          {!isHome && siteName && (
            <LocaleLink
              href="/"
              title={siteName}
              className="min-w-0 flex-1 truncate font-display text-[15px] font-semibold tracking-[-0.01em] text-ink hover:text-accent min-[900px]:flex-none"
            >
              {siteName}
            </LocaleLink>
          )}

          {/* Links e nao botoes: a lingua passou a ser o URL na Semana 8, e trocar de
              idioma tem de dar uma pagina partilhavel. Vai para a MESMA pagina na outra
              lingua — de /en/projetos para /pt/projetos, nao para a capa. */}
          <div className="flex shrink-0 items-center gap-0.5 font-mono text-[11px] font-medium leading-none">
            <Link
              href={`/pt${semLocale === "/" ? "" : semLocale}`}
              hrefLang="pt"
              aria-current={locale === "pt" ? "true" : undefined}
              className={`px-1.5 py-1 tracking-[0.06em] ${locale === "pt" ? "text-ink" : "text-ink-faint"}`}
            >
              PT
            </Link>
            <span className="text-ink-ghost">|</span>
            <Link
              href={`/en${semLocale === "/" ? "" : semLocale}`}
              hrefLang="en"
              aria-current={locale === "en" ? "true" : undefined}
              className={`px-1.5 py-1 tracking-[0.06em] ${locale === "en" ? "text-ink" : "text-ink-faint"}`}
            >
              EN
            </Link>
          </div>

          <div className="hidden min-[900px]:block min-[900px]:flex-1" />

          <a href={contactoHref} className={`ml-auto ${contactoClass} min-[900px]:hidden`}>
            {t.nav.contact}
            <span aria-hidden="true" className="text-[11px]">
              ↗
            </span>
          </a>
        </div>

        <div className="flex items-center justify-between gap-4 border-t border-hairline pt-3 min-[900px]:ml-auto min-[900px]:justify-end min-[900px]:gap-x-[clamp(16px,2vw,30px)] min-[900px]:border-0 min-[900px]:pt-0">
          <LocaleLink href="/sobre" className={LIGACAO}>
            {t.nav.about}
          </LocaleLink>
          <LocaleLink href="/projetos" className={`flex items-start gap-[3px] ${LIGACAO}`}>
            {t.nav.projects}
            <sup className="hidden font-mono text-[9px] font-medium tracking-[0.02em] text-accent min-[900px]:inline">
              {projectCount ?? "—"}
            </sup>
          </LocaleLink>
          <LocaleLink href="/experiencia" className={`flex items-start gap-[3px] ${LIGACAO}`}>
            {t.nav.experience}
            <sup className="hidden font-mono text-[9px] font-medium tracking-[0.02em] text-accent min-[900px]:inline">
              {experienceMonths === null ? "—" : formatDuration(experienceMonths, locale).replace(" ", "")}
            </sup>
          </LocaleLink>
          <span aria-hidden="true" className="hidden h-4 w-px bg-hairline-strong min-[900px]:block" />
          <a href={contactoHref} className={`hidden min-[900px]:flex ${contactoClass}`}>
            {t.nav.contact}
            <span aria-hidden="true" className="text-[11px]">
              ↗
            </span>
          </a>
        </div>
      </nav>
    </>
  );
}

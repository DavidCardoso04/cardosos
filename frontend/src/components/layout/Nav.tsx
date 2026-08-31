"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { stripLocale } from "@/lib/i18n/routing";
import { LocaleLink } from "./LocaleLink";
import { LINKEDIN_URL } from "@/lib/data/socials";
import { formatDuration } from "@/lib/utils/duration";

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
}) {
  const { locale, t } = useLocale();
  const pathname = usePathname();
  const semLocale = stripLocale(pathname);
  const isHome = semLocale === "/";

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

      {/* w-full obrigatório: como item de um contentor flex-col (layout.tsx), o mx-auto
          sozinho encolhe o nav ao tamanho do conteúdo em vez de o centrar a toda a largura. */}
      <nav className="relative z-[3] mx-auto flex w-full max-w-[1560px] flex-wrap items-center gap-x-7 gap-y-3.5 px-[clamp(20px,3.4vw,56px)] pt-[22px]">
        {/* Escondido na capa: lá já se está em casa, e o hero mostra o nome em grande.
            Nas sub-páginas é a única forma óbvia de voltar — e devolve-lhes identidade,
            que o redesenho tinha tirado ao remover o Header da Semana 3. */}
        {!isHome && siteName && (
          <LocaleLink
            href="/"
            className="font-display text-[15px] font-semibold tracking-[-0.01em] text-ink hover:text-accent"
          >
            {siteName}
          </LocaleLink>
        )}

        {/* Links e nao botoes: a lingua passou a ser o URL na Semana 8, e trocar de
            idioma tem de dar uma pagina partilhavel. Vai para a MESMA pagina na outra
            lingua — de /en/projetos para /pt/projetos, nao para a capa. */}
        <div className="flex items-center gap-0.5 font-mono text-[11px] font-medium leading-none">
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

        <div className="flex-1" />

        <div className="flex flex-wrap items-center gap-x-[clamp(16px,2vw,30px)] gap-y-3">
          <LocaleLink href="/sobre" className="font-body text-nav font-medium text-ink hover:text-accent">
            {t.nav.about}
          </LocaleLink>
          <LocaleLink
            href="/projetos"
            className="flex items-start gap-[3px] font-body text-nav font-medium text-ink hover:text-accent"
          >
            {t.nav.projects}
            <sup className="font-mono text-[9px] font-medium tracking-[0.02em] text-accent">
              {projectCount ?? "—"}
            </sup>
          </LocaleLink>
          <LocaleLink
            href="/experiencia"
            className="flex items-start gap-[3px] font-body text-nav font-medium text-ink hover:text-accent"
          >
            {t.nav.experience}
            <sup className="font-mono text-[9px] font-medium tracking-[0.02em] text-accent">
              {experienceMonths === null ? "—" : formatDuration(experienceMonths, locale).replace(" ", "")}
            </sup>
          </LocaleLink>
          <span aria-hidden="true" className="h-4 w-px bg-hairline-strong" />
          <a
            href={LINKEDIN_URL}
            className="flex items-center gap-2 rounded-pill bg-ink px-[18px] py-[11px] font-body text-[13px] font-medium text-paper hover:bg-accent"
          >
            {t.nav.contact}
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        </div>
      </nav>
    </>
  );
}

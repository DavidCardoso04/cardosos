"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { LocaleLink } from "./LocaleLink";

type BackLinkProps = {
  /** "home" volta à capa; "projects" volta à lista de projetos. */
  variant?: "home" | "projects";
  className?: string;
};

/**
 * Usa font-body e não font-mono: o P1 do Documento de Design (§1.1) reserva o
 * monoespaçado a valores vindos de máquina, e isto é texto escrito à mão. A versão
 * anterior, embutida no PageHeader, era mono a 9.5px em maiúsculas e passava
 * despercebida — ao ponto de dar a sensação de não haver forma de voltar atrás.
 */
export function BackLink({ variant = "home", className = "" }: BackLinkProps) {
  const { t } = useLocale();

  const href = variant === "projects" ? "/projetos" : "/";
  const label = variant === "projects" ? t.pages.backProjects : t.pages.backHome;

  return (
    <LocaleLink
      href={href}
      className={`inline-flex items-center gap-2 font-body text-[13px] font-medium text-ink-soft hover:text-accent ${className}`}
    >
      <span aria-hidden="true">←</span>
      {label}
    </LocaleLink>
  );
}

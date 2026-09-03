import type { Experience } from "@/lib/api/types";

const MESES_PT = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];
const MESES_EN = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

export function formatDuration(months: number, locale: "pt" | "en"): string {
  const years = Math.floor(months / 12);
  const rest = months % 12;
  const yearTag = locale === "pt" ? "a" : "y";
  if (years === 0) return `${rest}m`;
  if (rest === 0) return `${years}${yearTag}`;
  return `${years}${yearTag} ${rest}m`;
}

/** "Set 2025" / "Sep 2025" a partir de uma data `YYYY-MM-DD`, lida em UTC. */
export function monthYear(iso: string, locale: "pt" | "en"): string {
  const meses = locale === "pt" ? MESES_PT : MESES_EN;
  const d = new Date(iso);
  return `${meses[d.getUTCMonth()]} ${d.getUTCFullYear()}`;
}

/**
 * Formata uma data da API (`YYYY-MM-DD` ou ISO completo) na língua da página, sempre em
 * UTC. `new Date("2026-03-01")` é meia-noite UTC; formatada na zona local, a oeste de
 * Greenwich cai em 28 de fevereiro — e como servidor e browser podem estar em zonas
 * diferentes, o React acusava hydration mismatch. A zona fixa resolve as duas coisas.
 */
export function formatDate(iso: string, locale: "pt" | "en", options: Intl.DateTimeFormatOptions = {}): string {
  return new Date(iso).toLocaleDateString(locale === "en" ? "en-GB" : "pt-PT", { timeZone: "UTC", ...options });
}

export function entryRange(entry: Experience, locale: "pt" | "en"): string {
  const agora = locale === "pt" ? "Agora" : "Now";
  return `${monthYear(entry.startDate, locale)} — ${entry.endDate ? monthYear(entry.endDate, locale) : agora}`;
}

/**
 * Só entradas profissionais entram na conta. Somar também a formação daria, com os
 * dados reais, 8a 8m em vez de 1a 9m — leria como experiência profissional e não
 * aguentaria escrutínio numa entrevista.
 */
export function professionalMonths(experiences: Experience[]): number {
  return experiences.filter((e) => e.professional).reduce((sum, e) => sum + e.durationMonths, 0);
}

export function totalExperience(experiences: Experience[], locale: "pt" | "en"): string {
  return "total " + formatDuration(professionalMonths(experiences), locale);
}

/** Versão sem espaços, para o contador sobrescrito do nav: `1a9m`. */
export function totalExperienceShort(experiences: Experience[], locale: "pt" | "en"): string {
  return formatDuration(professionalMonths(experiences), locale).replace(" ", "");
}

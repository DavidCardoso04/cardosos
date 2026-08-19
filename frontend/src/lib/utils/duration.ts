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

export function entryRange(entry: Experience, locale: "pt" | "en"): string {
  const meses = locale === "pt" ? MESES_PT : MESES_EN;
  const label = (iso: string) => {
    const d = new Date(iso);
    return `${meses[d.getUTCMonth()]} ${d.getUTCFullYear()}`;
  };
  const agora = locale === "pt" ? "Agora" : "Now";
  return `${label(entry.startDate)} — ${entry.endDate ? label(entry.endDate) : agora}`;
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

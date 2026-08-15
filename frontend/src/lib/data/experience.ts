export type ExperienceEntry = {
  company: string;
  role: { pt: string; en: string };
  /** Primeiro dia do mês de início, formato ISO. */
  start: string;
  /** Primeiro dia do mês de fim, ou null se ainda é o emprego atual. */
  end: string | null;
};

// Conteúdo editorial estático — liga-se a portfolio_experience quando o painel
// de administração (Semana 4+) existir para o gerir. Editar aqui diretamente até lá.
// SUBSTITUIR PELOS DADOS REAIS DO DAVID ANTES DE PUBLICAR: as entradas abaixo vêm
// do mockup de desenho e são fictícias.
export const EXPERIENCE: ExperienceEntry[] = [
  {
    company: "Sistemas Atlântico",
    role: { pt: "Application Support & Development", en: "Application Support & Development" },
    start: "2024-03-01",
    end: null,
  },
  {
    company: "Norvia IT Services",
    role: { pt: "Analista de Suporte Técnico", en: "Technical Support Analyst" },
    start: "2022-09-01",
    end: "2024-02-01",
  },
  {
    company: "Datalis",
    role: { pt: "Service Desk", en: "Service Desk" },
    start: "2022-01-01",
    end: "2022-08-01",
  },
];

const MONTHS_PT = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];
const MONTHS_EN = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

// `end` é o primeiro dia do ÚLTIMO mês trabalhado, não o mês seguinte ao fim — por isso
// a contagem é inclusiva nos dois extremos: Jan 2022 a Ago 2022 são 8 meses, não 7.
function monthsBetween(startIso: string, endIso: string | null): number {
  const start = new Date(startIso);
  const end = endIso ? new Date(endIso) : new Date();
  return (end.getFullYear() - start.getFullYear()) * 12 + (end.getMonth() - start.getMonth()) + 1;
}

export function formatDuration(months: number, locale: "pt" | "en"): string {
  const years = Math.floor(months / 12);
  const rest = months % 12;
  const yearTag = locale === "pt" ? "a" : "y";
  if (years === 0) return `${rest}m`;
  if (rest === 0) return `${years}${yearTag}`;
  return `${years}${yearTag} ${rest}m`;
}

export function entryDuration(entry: ExperienceEntry, locale: "pt" | "en"): string {
  return formatDuration(monthsBetween(entry.start, entry.end), locale);
}

export function entryRange(entry: ExperienceEntry, locale: "pt" | "en"): string {
  const months = locale === "pt" ? MONTHS_PT : MONTHS_EN;
  const start = new Date(entry.start);
  const label = (d: Date) => `${months[d.getMonth()]} ${d.getFullYear()}`;
  const now = locale === "pt" ? "Agora" : "Now";
  return `${label(start)} — ${entry.end ? label(new Date(entry.end)) : now}`;
}

function totalMonths(): number {
  return EXPERIENCE.reduce((sum, entry) => sum + monthsBetween(entry.start, entry.end), 0);
}

export function totalExperience(locale: "pt" | "en"): string {
  return "total " + formatDuration(totalMonths(), locale);
}

/** Versão sem espaços, para o contador sobrescrito do nav: `4a8m`. */
export function totalExperienceShort(locale: "pt" | "en"): string {
  return formatDuration(totalMonths(), locale).replace(" ", "");
}

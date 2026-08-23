export type ApiEnvelope<T> = {
  data: T;
  meta: { source: string; syncedAt: string | null; isStale: boolean };
};

// Resultado de uma chamada à API do ponto de vista de quem desenha o ecrã. A distinção
// entre "não há nada" e "não deu para saber" é o que permite ao site dizer a verdade
// quando o back-end está em baixo, em vez de mostrar "sem projetos ainda" (P2 do
// Documento de Design).
export type ApiResult<T> =
  | { ok: true; data: T; syncedAt: string | null }
  | { ok: false; reason: "missing" | "unreachable" };

export type LanguageShare = { name: string; percentage: number };

export type NowPlaying = {
  title: string;
  artist: string | null;
  album: string | null;
  url: string | null;
  progressMs: number;
  durationMs: number;
};

export type LastActivity = {
  name: string;
  type: string;
  distanceMeters: number;
  movingTimeSeconds: number;
  startedAt: string | null;
};

export type CodingStats = {
  totalSeconds: number;
  humanReadable: string;
  languages: LanguageShare[];
};

export type ProjectSummary = {
  slug: string;
  name: string;
  description: string | null;
  primaryLanguage: string | null;
  languages: LanguageShare[];
  stars: number;
  forks: number;
  repoUrl: string | null;
  homepageUrl: string | null;
  pushedAt: string | null;
  featured: boolean;
};

export type ProjectDetail = {
  slug: string;
  name: string;
  description: string | null;
  primaryLanguage: string | null;
  languages: LanguageShare[];
  stars: number;
  forks: number;
  repoUrl: string | null;
  homepageUrl: string | null;
  pushedAt: string | null;
  readmeMarkdown: string | null;
  topics: string[];
};

export type SourceStatus = {
  source: string;
  state: "fault" | "stale" | "live";
  syncedAt: string | null;
  summary: string;
};

export type SystemStatus = { sources: SourceStatus[] };

export type ContributionDay = { date: string; contributionCount: number; color: string; weekday: string };
export type ContributionWeek = { contributionDays: ContributionDay[] };
export type ContributionCalendar = { totalContributions: number; weeks: ContributionWeek[] };

export type ExperienceKind = "WORK" | "INTERNSHIP" | "EDUCATION" | "CERTIFICATION";

export type Experience = {
  kind: ExperienceKind;
  organization: string;
  role: string;
  location: string | null;
  /** ISO, primeiro dia do mês de início. */
  startDate: string;
  /** null = atual. */
  endDate: string | null;
  description: string | null;
  current: boolean;
  /** true só para WORK e INTERNSHIP — é o que conta para o total de experiência. */
  professional: boolean;
  /** Calculado no back-end, que é quem tem as datas. */
  durationMonths: number;
};

export type TechStack = { name: string; category: string };

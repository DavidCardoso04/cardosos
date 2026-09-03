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

export type CodingStats = {
  totalSeconds: number;
  humanReadable: string;
  languages: LanguageShare[];
};

export type ProjectStatus = "DONE" | "IN_PROGRESS" | "STARTING" | "PENDING";

/** O que o painel vê: tudo o que pode editar, mais o que precisa para se orientar. */
export type ProjectAdmin = {
  slug: string;
  name: string;
  primaryLanguage: string | null;
  stars: number;
  pushedAt: string | null;
  featured: boolean;
  hidden: boolean;
  sortOrder: number | null;
  status: ProjectStatus | null;
  descriptionPt: string | null;
  descriptionEn: string | null;
  codeFile: string | null;
  codeSnippet: string | null;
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
  status: ProjectStatus | null;
  codeFile: string | null;
  codeSnippet: string | null;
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
  status: ProjectStatus | null;
  codeFile: string | null;
  codeSnippet: string | null;
};

export type SourceStatus = {
  source: string;
  /** "off" = fonte por configurar (sem chave); "fault" = configurada mas nunca sincronizou. */
  state: "off" | "fault" | "stale" | "live";
  syncedAt: string | null;
};

export type SystemStatus = { sources: SourceStatus[] };

export type ContributionDay = { date: string; contributionCount: number; color: string; weekday: string };
export type ContributionWeek = { contributionDays: ContributionDay[] };
export type ContributionCalendar = { totalContributions: number; weeks: ContributionWeek[] };

export type ExperienceKind = "WORK" | "INTERNSHIP" | "EDUCATION" | "CERTIFICATION";

export type Experience = {
  id: string;
  kind: ExperienceKind;
  organization: string;
  organizationUrl: string | null;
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
  technologies: string[];
  /** Só em certificações. */
  credentialId: string | null;
  credentialUrl: string | null;
  expiresAt: string | null;
  /** Calculado no back-end, que é quem tem as datas. */
  durationMonths: number;
};

export type TechStack = { name: string; category: string; featured: boolean };

/** O que o painel vê de uma entrada do percurso: os dois idiomas e os campos de credencial. */
export type ExperienceAdmin = {
  id: string;
  kind: ExperienceKind;
  organization: string;
  organizationUrl: string | null;
  role: string;
  location: string | null;
  startDate: string;
  endDate: string | null;
  descriptionPt: string | null;
  descriptionEn: string | null;
  technologies: string | null;
  credentialId: string | null;
  credentialUrl: string | null;
  expiresAt: string | null;
  sortOrder: number;
};

export type StackCategory = "LANGUAGE" | "FRAMEWORK" | "DATABASE" | "TOOL" | "CLOUD";

/** O que o painel vê da stack: inclui os invisíveis e a ordem. */
export type StackItemAdmin = {
  id: string;
  name: string;
  category: StackCategory;
  sortOrder: number;
  visible: boolean;
  /** Editorial: o que se domina, marcado no painel. */
  featured: boolean;
};

/** Os campos do perfil, nos dois idiomas — é o que o painel edita. */
export type ProfileAdmin = {
  rolePt: string; roleEn: string;
  heroLinePt: string; heroLineEn: string;
  bioPt: string; bioEn: string;
  aboutLeadPt: string; aboutLeadEn: string;
  basePt: string; baseEn: string;
  availabilityPt: string; availabilityEn: string;
  languagesPt: string; languagesEn: string;
  photoCaptionPt: string; photoCaptionEn: string;
  photoAltPt: string; photoAltEn: string;
  githubUrl: string; linkedinUrl: string;
  ownerName: string; siteName: string | null; siteUrl: string | null;
  metaTitlePt: string | null; metaTitleEn: string | null;
  metaDescriptionPt: string | null; metaDescriptionEn: string | null;
  motivationsPt: string | null; motivationsEn: string | null;
  beyondCodePt: string | null; beyondCodeEn: string | null;
};

/** O texto que o site diz sobre o David, já resolvido no idioma pedido. */
export type Profile = {
  role: string;
  heroLine: string;
  bio: string;
  aboutLead: string;
  base: string;
  availability: string;
  languages: string;
  photoCaption: string;
  photoAlt: string;
  githubUrl: string;
  linkedinUrl: string;
  /** Identidade: o que era preciso caçar em catorze ficheiros até 2026-08-31. */
  ownerName: string;
  siteName: string;
  siteUrl: string | null;
  metaTitle: string;
  metaDescription: string | null;
  motivations: string[];
  beyondCode: string | null;
};

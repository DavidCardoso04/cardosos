export type ApiEnvelope<T> = {
  data: T;
  meta: { source: string; syncedAt: string | null; isStale: boolean };
};

export type LanguageShare = { name: string; percentage: number };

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

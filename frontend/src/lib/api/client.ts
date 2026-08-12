import type {
  ApiEnvelope,
  ContributionCalendar,
  ProjectDetail,
  ProjectSummary,
  SystemStatus,
} from "./types";

const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

async function apiFetch<T>(path: string, revalidateSeconds: number): Promise<ApiEnvelope<T> | null> {
  const res = await fetch(`${API_URL}${path}`, { next: { revalidate: revalidateSeconds } });
  if (res.status === 404) {
    return null;
  }
  if (!res.ok) {
    throw new Error(`Pedido falhou: ${path} (${res.status})`);
  }
  return res.json();
}

export function getProjects(params: { featured?: boolean; limit?: number } = {}) {
  const query = new URLSearchParams();
  if (params.featured) query.set("featured", "true");
  if (params.limit) query.set("limit", String(params.limit));
  const qs = query.toString();
  return apiFetch<ProjectSummary[]>(`/projects${qs ? `?${qs}` : ""}`, 300);
}

export function getProjectBySlug(slug: string) {
  return apiFetch<ProjectDetail>(`/projects/${slug}`, 300);
}

// /system/status é da Semana 1, anterior ao ApiEnvelope (Semana 2) — devolve
// { sources: [...] } diretamente, sem { data, meta }. Um endpoint com N fontes,
// cada uma com o seu próprio syncedAt, não encaixa bem no envelope de "uma fonte,
// um syncedAt" dos outros endpoints; mantém-se a forma própria em vez de forçar.
export async function getSystemStatus(): Promise<SystemStatus | null> {
  const res = await fetch(`${API_URL}/system/status`, { next: { revalidate: 60 } });
  if (!res.ok) {
    return null;
  }
  return res.json();
}

export function getGithubStats() {
  return apiFetch<ContributionCalendar>("/stats/github", 300);
}

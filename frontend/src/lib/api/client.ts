import type {
  ApiEnvelope,
  ContributionCalendar,
  ProjectDetail,
  ProjectSummary,
  SystemStatus,
  Experience,
  TechStack,
} from "./types";

const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

// Nunca lança. `null` significa sempre "sem dados a mostrar", seja porque o recurso não
// existe (404) ou porque o back-end não respondeu. Quem chama já trata `null` com
// `?? []`, por isso não precisa de try/catch próprio.
//
// A razão de não lançar: o `next build` pré-renderiza estas páginas, e uma exceção aqui
// aborta o build inteiro — o site deixava de poder ser construído sem um back-end vivo
// com dados sincronizados (impossível de garantir em CI). Com `revalidate`, as páginas
// pré-renderizadas vazias voltam a buscar sozinhas assim que a API responder, sem deploy novo.
async function apiFetch<T>(path: string, revalidateSeconds: number): Promise<ApiEnvelope<T> | null> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}${path}`, { next: { revalidate: revalidateSeconds } });
  } catch (cause) {
    console.warn(`[api] ${path} inacessível — a servir vazio`, cause);
    return null;
  }
  if (res.status === 404) {
    return null;
  }
  if (!res.ok) {
    console.warn(`[api] ${path} respondeu ${res.status} — a servir vazio`);
    return null;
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
  let res: Response;
  try {
    res = await fetch(`${API_URL}/system/status`, { next: { revalidate: 60 } });
  } catch (cause) {
    // Mesma razão do apiFetch: back-end em baixo não pode derrubar quem chama.
    console.warn("[api] /system/status inacessível", cause);
    return null;
  }
  if (!res.ok) {
    return null;
  }
  return res.json();
}

export function getGithubStats() {
  return apiFetch<ContributionCalendar>("/stats/github", 300);
}

export function getExperience() {
  return apiFetch<Experience[]>("/experience", 300);
}

export function getStack() {
  return apiFetch<TechStack[]>("/stack", 300);
}

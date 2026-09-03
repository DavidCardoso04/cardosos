import type {
  ApiEnvelope,
  ApiResult,
  CodingStats,
  ContributionCalendar,
  ProjectDetail,
  Profile,
  ProjectSummary,
  SystemStatus,
  Experience,
  TechStack,
} from "./types";
import { API_URL } from "./proxy";

// Nunca lança. Devolve um ApiResult que separa "não existe" (404) de "não deu para
// saber" (rede em baixo, 5xx) — é essa diferença que impede o site de dizer "ainda não
// há projetos" quando o que há é um back-end em baixo.
//
// A razão de não lançar: o `next build` pré-renderiza estas páginas, e uma exceção aqui
// aborta o build inteiro — o site deixava de poder ser construído sem um back-end vivo
// com dados sincronizados (impossível de garantir em CI). Com `revalidate`, as páginas
// pré-renderizadas voltam a buscar sozinhas assim que a API responder, sem deploy novo.
async function apiFetch<T>(path: string, revalidateSeconds: number): Promise<ApiResult<T>> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}${path}`, { next: { revalidate: revalidateSeconds } });
  } catch (cause) {
    console.warn(`[api] ${path} inacessível`, cause);
    return { ok: false, reason: "unreachable" };
  }
  if (res.status === 404) {
    return { ok: false, reason: "missing" };
  }
  if (!res.ok) {
    console.warn(`[api] ${path} respondeu ${res.status}`);
    return { ok: false, reason: "unreachable" };
  }
  // Um 200 que nao e JSON (pagina de erro de um proxy, por exemplo) contava como
  // excecao e abortava o build — o contrato de "nunca lanca" tem de cobrir o parse.
  try {
    const envelope: ApiEnvelope<T> = await res.json();
    return { ok: true, data: envelope.data, syncedAt: envelope.meta?.syncedAt ?? null };
  } catch (cause) {
    console.warn(`[api] ${path} respondeu com corpo ilegível`, cause);
    return { ok: false, reason: "unreachable" };
  }
}

// "A fonte não respondeu" — o caso em que o ecrã tem de avisar em vez de mostrar vazio.
// Um 404 não conta: aí a resposta chegou e diz mesmo que não há nada.
export function isUnreachable(result: ApiResult<unknown>): boolean {
  return !result.ok && result.reason === "unreachable";
}

export function getProjects(params: { featured?: boolean; limit?: number; locale?: string } = {}) {
  const query = new URLSearchParams();
  if (params.featured) query.set("featured", "true");
  if (params.limit) query.set("limit", String(params.limit));
  if (params.locale) query.set("locale", params.locale);
  const qs = query.toString();
  return apiFetch<ProjectSummary[]>(`/projects${qs ? `?${qs}` : ""}`, 300);
}

export function getProjectBySlug(slug: string, locale?: string) {
  const qs = locale ? `?locale=${locale}` : "";
  // O slug vem do URL do visitante: codificado, nao pode acrescentar segmentos nem query.
  return apiFetch<ProjectDetail>(`/projects/${encodeURIComponent(slug)}${qs}`, 300);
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
  return res.json().catch(() => null);
}

export function getGithubStats() {
  return apiFetch<ContributionCalendar>("/stats/github", 300);
}

// 15 min: a sincronizacao da WakaTime corre uma vez por dia, nao vale a pena pedir mais.
export function getCodingStats() {
  return apiFetch<CodingStats>("/stats/coding", 900);
}

export function getExperience(locale?: string) {
  const qs = locale ? `?locale=${locale}` : "";
  return apiFetch<Experience[]>(`/experience${qs}`, 300);
}

export function getProfile(locale?: string) {
  const qs = locale ? `?locale=${locale}` : "";
  return apiFetch<Profile>(`/profile${qs}`, 300);
}

export function getStack() {
  return apiFetch<TechStack[]>("/stack", 300);
}

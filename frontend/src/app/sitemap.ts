import type { MetadataRoute } from "next";
import { getProjects } from "@/lib/api/client";
import { LOCALES } from "@/lib/i18n/routing";
import { baseDoSite, perfilParaSeo } from "@/lib/seo/metadata";

const ROTAS = ["", "/projetos", "/experiencia", "/sobre", "/contacto", "/este-site"] as const;

export default async function sitemap(): Promise<MetadataRoute.Sitemap> {
  // getProjects() nunca lança (Semana 6): com o back-end em baixo o sitemap sai com as
  // páginas fixas e sem os projetos, em vez de falhar o build.
  const [result, perfil] = await Promise.all([getProjects(), perfilParaSeo("pt")]);
  const projetos = result.ok ? result.data : [];
  // O dominio vem do perfil; sem back-end cai para a constante e o build continua.
  const SITE_URL = baseDoSite(perfil);

  const paginas: MetadataRoute.Sitemap = LOCALES.flatMap((locale) =>
    ROTAS.map((rota) => ({
      url: `${SITE_URL}/${locale}${rota}`,
      changeFrequency: "weekly" as const,
      priority: rota === "" ? 1 : 0.7,
      alternates: {
        languages: Object.fromEntries(LOCALES.map((l) => [l, `${SITE_URL}/${l}${rota}`])),
      },
    })),
  );

  const detalhes: MetadataRoute.Sitemap = LOCALES.flatMap((locale) =>
    projetos.map((p) => ({
      url: `${SITE_URL}/${locale}/projetos/${p.slug}`,
      lastModified: p.pushedAt ? new Date(p.pushedAt) : undefined,
      changeFrequency: "weekly" as const,
      priority: 0.6,
    })),
  );

  return [...paginas, ...detalhes];
}

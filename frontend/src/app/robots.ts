import type { MetadataRoute } from "next";
import { baseDoSite, perfilParaSeo } from "@/lib/seo/metadata";

export default async function robots(): Promise<MetadataRoute.Robots> {
  const SITE_URL = baseDoSite(await perfilParaSeo("pt"));

  return {
    // /admin e /api não têm nada que ver com pesquisa: um é ferramenta atrás de login,
    // o outro é o proxy do back-end.
    rules: { userAgent: "*", allow: "/", disallow: ["/admin", "/api/"] },
    sitemap: `${SITE_URL}/sitemap.xml`,
    host: SITE_URL,
  };
}

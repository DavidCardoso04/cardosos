import type { Profile } from "@/lib/api/types";
import { SITE_URL } from "@/lib/seo/metadata";

/**
 * JSON-LD para o Google perceber que isto é a página de uma pessoa, e qual.
 *
 * Este é o único dangerouslySetInnerHTML do projeto. Até 2026-08-31 o conteúdo eram
 * constantes escritas aqui; agora vem do perfil, que se edita no painel — e isso muda o
 * risco. O JSON.stringify escapa aspas mas **não** escapa `/`, portanto um valor com
 * `</script>` fechava o bloco e o resto era interpretado como HTML. Daí o escape do `<`.
 */
export function StructuredData({ locale, profile }: { locale: string; profile: Profile | null }) {
  // Sem perfil nao ha nada de verdadeiro para declarar ao Google.
  if (!profile) {
    return null;
  }

  const base = profile.siteUrl ?? SITE_URL;
  const dados = {
    "@context": "https://schema.org",
    "@type": "Person",
    name: profile.ownerName,
    jobTitle: profile.role,
    url: `${base}/${locale}`,
    image: `${base}/retrato.jpg`,
    sameAs: [profile.linkedinUrl, profile.githubUrl].filter(Boolean),
    knowsAbout: ["Java", "Spring Boot", "TypeScript", "Next.js", "PostgreSQL"],
  };

  // JSON.stringify e não string à mão: uma aspa no cargo partia o bloco todo. O replace
  // fecha o resto: o `<` sai escapado, que o JSON entende e o browser não lê como etiqueta.
  const json = JSON.stringify(dados).replace(/</g, "\u003c");

  return <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: json }} />;
}

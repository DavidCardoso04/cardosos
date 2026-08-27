import { GITHUB_URL, LINKEDIN_URL } from "@/lib/data/socials";
import { SITE_URL } from "@/lib/seo/metadata";

/**
 * JSON-LD para o Google perceber que isto é a página de uma pessoa, e qual.
 *
 * Este é o único dangerouslySetInnerHTML do projeto, e é aceitável porque o conteúdo é
 * gerado aqui a partir de constantes — nada vem do utilizador nem da API. O resto do
 * site continua sem ele (§772: resposta do modelo renderizada como texto simples).
 */
export function StructuredData({ locale }: { locale: string }) {
  const dados = {
    "@context": "https://schema.org",
    "@type": "Person",
    name: "David Cardoso",
    jobTitle:
      locale === "en" ? "Application Support & Development" : "Suporte e Desenvolvimento Aplicacional",
    url: `${SITE_URL}/${locale}`,
    image: `${SITE_URL}/david-cardoso.jpg`,
    sameAs: [LINKEDIN_URL, GITHUB_URL].filter(Boolean),
    knowsAbout: ["Java", "Spring Boot", "TypeScript", "Next.js", "PostgreSQL"],
  };

  return (
    // JSON.stringify e não string à mão: uma aspa no jobTitle partia o bloco todo.
    <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(dados) }} />
  );
}

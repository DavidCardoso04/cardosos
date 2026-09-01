import { getExperience, isUnreachable } from "@/lib/api/client";
import { ExperienceDetail } from "@/components/experience/ExperienceDetail";
import { perfilParaSeo, tituloDaPagina } from "@/lib/seo/metadata";

/** Titulo com o nome do site, que vem do perfil — ate 2026-08-31 estava escrito aqui. */
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const perfil = await perfilParaSeo(locale);
  return { title: tituloDaPagina(locale === "en" ? "Track record" : "Percurso", perfil) };
}

export default async function ExperiencePage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getExperience(locale);
  return <ExperienceDetail experiences={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

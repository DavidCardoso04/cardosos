import { getExperience, isUnreachable } from "@/lib/api/client";
import { ExperienceDetail } from "@/components/experience/ExperienceDetail";
import { metadadosDaPagina } from "@/lib/seo/metadata";

export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return metadadosDaPagina(locale, "experience", "/experiencia");
}

export default async function ExperiencePage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getExperience(locale);
  return <ExperienceDetail experiences={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

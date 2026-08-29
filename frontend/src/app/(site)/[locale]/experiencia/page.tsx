import { getExperience, isUnreachable } from "@/lib/api/client";
import { ExperienceDetail } from "@/components/experience/ExperienceDetail";

export const metadata = { title: "Percurso — David Cardoso" };

export default async function ExperiencePage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getExperience(locale);
  return <ExperienceDetail experiences={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

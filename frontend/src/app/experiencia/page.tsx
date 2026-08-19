import { getExperience, isUnreachable } from "@/lib/api/client";
import { ExperienceDetail } from "@/components/experience/ExperienceDetail";

export const metadata = { title: "Percurso — David Cardoso" };

export default async function ExperiencePage() {
  const result = await getExperience();
  return <ExperienceDetail experiences={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

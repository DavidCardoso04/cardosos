import { getExperience, getStack, isUnreachable } from "@/lib/api/client";
import { AboutDetail } from "@/components/about/AboutDetail";

export const metadata = { title: "Sobre — David Cardoso" };

export default async function AboutPage() {
  // Em paralelo: são duas leituras independentes e não vale a pena somar latências.
  const [stackResult, experienceResult] = await Promise.all([getStack(), getExperience()]);

  return (
    <AboutDetail
      stack={stackResult.ok ? stackResult.data : []}
      unavailable={isUnreachable(stackResult)}
      experience={experienceResult.ok ? experienceResult.data : []}
      experienceUnavailable={isUnreachable(experienceResult)}
    />
  );
}

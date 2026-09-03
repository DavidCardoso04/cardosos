import { getExperience, getProfile, getStack, isUnreachable } from "@/lib/api/client";
import { AboutDetail } from "@/components/about/AboutDetail";
import { metadadosDaPagina } from "@/lib/seo/metadata";

export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return metadadosDaPagina(locale, "about", "/sobre");
}

export default async function AboutPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  // Em paralelo: são leituras independentes e não vale a pena somar latências.
  const [stackResult, experienceResult, profileResult] = await Promise.all([
    getStack(),
    getExperience(locale),
    getProfile(locale),
  ]);

  return (
    <AboutDetail
      stack={stackResult.ok ? stackResult.data : []}
      unavailable={isUnreachable(stackResult)}
      experience={experienceResult.ok ? experienceResult.data : []}
      experienceUnavailable={isUnreachable(experienceResult)}
      profile={profileResult.ok ? profileResult.data : null}
    />
  );
}

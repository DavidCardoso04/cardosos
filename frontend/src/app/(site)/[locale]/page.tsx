import {
  getCodingStats,
  getExperience,
  getGithubStats,
  getProfile,
  getProjects,
  getStack,
  isUnreachable,
} from "@/lib/api/client";
import { Hero } from "@/components/landing/Hero";
import { AboutSection } from "@/components/landing/AboutSection";
import { ProjectsSection } from "@/components/landing/ProjectsSection";
import { ExperienceSection } from "@/components/landing/ExperienceSection";
import { StackSection } from "@/components/landing/StackSection";
import { CtaSection } from "@/components/landing/CtaSection";
import { alternatesDaPagina } from "@/lib/seo/metadata";

// Titulo e descricao vem do layout; aqui so o canonical/hreflang da capa, que deixou de
// estar no layout para nao ser herdado pelas paginas interiores.
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return { alternates: alternatesDaPagina(locale) };
}

export default async function HomePage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const [projectsResult, experienceResult, stackResult, codingResult, profileResult, contributionsResult] =
    await Promise.all([
    getProjects({ limit: 6, locale }),
    getExperience(locale),
    getStack(),
    getCodingStats(),
    getProfile(locale),
    getGithubStats(),
  ]);
  const profile = profileResult.ok ? profileResult.data : null;

  return (
    <>
      <Hero profile={profile} />
      <AboutSection
        coding={codingResult}
        profile={profile}
        contributions={contributionsResult.ok ? contributionsResult.data : null}
      />
      <ProjectsSection
        projects={projectsResult.ok ? projectsResult.data : []}
        unavailable={isUnreachable(projectsResult)}
      />
      <ExperienceSection
        experiences={experienceResult.ok ? experienceResult.data : []}
        unavailable={isUnreachable(experienceResult)}
      />
      <StackSection
        stack={stackResult.ok ? stackResult.data : []}
        unavailable={isUnreachable(stackResult)}
      />
      <CtaSection profile={profile} />
    </>
  );
}

import {
  getCodingStats,
  getExperience,
  getLastActivity,
  getNowPlaying,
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

export default async function HomePage() {
  const [projectsResult, experienceResult, stackResult, codingResult, nowPlayingResult, activityResult] =
    await Promise.all([
      getProjects({ limit: 6 }),
      getExperience(),
      getStack(),
      getCodingStats(),
      getNowPlaying(),
      getLastActivity(),
    ]);

  return (
    <>
      <Hero />
      <AboutSection coding={codingResult} nowPlaying={nowPlayingResult} lastActivity={activityResult} />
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
      <CtaSection />
    </>
  );
}

import { getExperience, getProjects, getStack } from "@/lib/api/client";
import { Hero } from "@/components/landing/Hero";
import { AboutSection } from "@/components/landing/AboutSection";
import { ProjectsSection } from "@/components/landing/ProjectsSection";
import { ExperienceSection } from "@/components/landing/ExperienceSection";
import { StackSection } from "@/components/landing/StackSection";
import { CtaSection } from "@/components/landing/CtaSection";

export default async function HomePage() {
  const [projectsResult, experienceResult, stackResult] = await Promise.all([
    getProjects({ limit: 6 }),
    getExperience(),
    getStack(),
  ]);

  return (
    <>
      <Hero />
      <AboutSection />
      <ProjectsSection projects={projectsResult.ok ? projectsResult.data : []} />
      <ExperienceSection experiences={experienceResult.ok ? experienceResult.data : []} />
      <StackSection stack={stackResult.ok ? stackResult.data : []} />
      <CtaSection />
    </>
  );
}

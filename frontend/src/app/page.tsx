import { getProjects } from "@/lib/api/client";
import { Hero } from "@/components/landing/Hero";
import { AboutSection } from "@/components/landing/AboutSection";
import { ProjectsSection } from "@/components/landing/ProjectsSection";
import { ExperienceSection } from "@/components/landing/ExperienceSection";
import { StackSection } from "@/components/landing/StackSection";
import { CtaSection } from "@/components/landing/CtaSection";

export default async function HomePage() {
  const result = await getProjects({ limit: 6 });
  const projects = result?.data ?? [];

  return (
    <>
      <Hero />
      <AboutSection />
      <ProjectsSection projects={projects} />
      <ExperienceSection />
      <StackSection />
      <CtaSection />
    </>
  );
}

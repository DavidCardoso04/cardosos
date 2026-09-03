import { getProjects, isUnreachable } from "@/lib/api/client";
import { ProjectsIndex } from "@/components/portfolio/ProjectsIndex";
import { metadadosDaPagina } from "@/lib/seo/metadata";

export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return metadadosDaPagina(locale, "projects", "/projetos");
}

export default async function ProjectsIndexPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getProjects({ locale });
  return <ProjectsIndex projects={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

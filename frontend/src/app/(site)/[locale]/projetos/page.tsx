import { getProjects, isUnreachable } from "@/lib/api/client";
import { ProjectsIndex } from "@/components/portfolio/ProjectsIndex";
import { perfilParaSeo, tituloDaPagina } from "@/lib/seo/metadata";

/** Titulo com o nome do site, que vem do perfil — ate 2026-08-31 estava escrito aqui. */
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const perfil = await perfilParaSeo(locale);
  return { title: tituloDaPagina(locale === "en" ? "Projects" : "Projetos", perfil) };
}

export default async function ProjectsIndexPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getProjects({ locale });
  return <ProjectsIndex projects={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

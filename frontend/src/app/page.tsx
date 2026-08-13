import { getGithubStats, getProjects } from "@/lib/api/client";
import { Section } from "@/components/layout/Section";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";
import { StackGrid } from "@/components/portfolio/StackGrid";
import { Timeline } from "@/components/portfolio/Timeline";
import { ContributionHeatmap } from "@/components/stats/ContributionHeatmap";
import { StatCard } from "@/components/stats/StatCard";

export default async function HomePage() {
  const featured = await getProjects({ featured: true, limit: 6 });
  const projects = featured?.data ?? [];
  const stats = await getGithubStats();
  const calendar = stats?.data ?? null;

  return (
    <>
      <section className="mx-auto flex max-w-[1120px] flex-col gap-4 px-6 py-16 md:py-20">
        <h1 className="font-display font-width-xl text-display-xl text-ink">
          David Cardoso
        </h1>
        <p className="max-w-xl text-body-lg text-ink-soft">
          Desenvolvedor de sistemas. Este site atualiza-se sozinho.
        </p>
      </section>

      <Section
        id="projetos"
        title="Projetos em destaque"
        rail={<SourceRail kind="synced" source="github" syncedAt={featured?.meta.syncedAt ?? null} />}
        action={{ label: "ver todos", href: "/projetos" }}
      >
        <ProjectGrid projects={projects} />
      </Section>

      <Section
        id="atividade"
        title="Atividade"
        rail={<SourceRail kind="synced" source="github" syncedAt={stats?.meta.syncedAt ?? null} />}
      >
        <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
          <StatCard label="Repositórios" value={projects.length} />
          <StatCard label="Contribuições (ano)" value={calendar?.totalContributions ?? "—"} />
          <StatCard label="Stars totais" value={projects.reduce((sum, p) => sum + p.stars, 0)} />
        </div>
        <div className="mt-6">
          <ContributionHeatmap calendar={calendar} />
        </div>
      </Section>

      <Section id="stack" title="Stack e percurso" rail={<SourceRail kind="editorial" />}>
        <div className="grid grid-cols-1 gap-10 md:grid-cols-2">
          <StackGrid />
          <Timeline />
        </div>
      </Section>
    </>
  );
}

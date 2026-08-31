import { notFound } from "next/navigation";
import Markdown from "react-markdown";
import rehypeSanitize from "rehype-sanitize";
import { getProjectBySlug, getProjects } from "@/lib/api/client";
import { perfilParaSeo } from "@/lib/seo/metadata";
import { LOCALES } from "@/lib/i18n/routing";
import { BackLink } from "@/components/layout/BackLink";
import { LanguageBar } from "@/components/portfolio/LanguageBar";

export async function generateStaticParams() {
  const result = await getProjects();
  const slugs = result.ok ? result.data.map((p) => p.slug) : [];
  // Uma pagina por projeto E por lingua: sem o locale aqui, /en/projetos/<slug> caia
  // em renderizacao dinamica e perdia o ISR.
  return LOCALES.flatMap((locale) => slugs.map((slug) => ({ locale, slug })));
}

export async function generateMetadata({ params }: { params: Promise<{ locale: string; slug: string }> }) {
  const { locale, slug } = await params;
  const [result, perfil] = await Promise.all([getProjectBySlug(slug, locale), perfilParaSeo(locale)]);
  if (!result.ok) return {};
  const nome = perfil?.siteName ?? perfil?.ownerName ?? "";

  const p = result.data;
  // Nem todos os repositórios têm descrição no GitHub, e uma página sem meta description
  // não é indexada como deve. A alternativa é construída a partir de dados reais do
  // próprio projeto — nada inventado.
  const descricao =
    p.description ??
    [
      locale === "en" ? `Project ${p.name}` : `Projeto ${p.name}`,
      p.primaryLanguage,
      nome ? (locale === "en" ? `in ${nome}'s portfolio` : `no portfólio de ${nome}`) : null,
    ]
      .filter(Boolean)
      .join(" · ");

  return {
    title: nome ? `${p.name} — ${nome}` : p.name,
    description: descricao,
    alternates: {
      canonical: `/${locale}/projetos/${slug}`,
      languages: {
        pt: `/pt/projetos/${slug}`,
        en: `/en/projetos/${slug}`,
        "x-default": `/pt/projetos/${slug}`,
      },
    },
    openGraph: { type: "article", title: nome ? `${p.name} — ${nome}` : p.name, description: descricao },
  };
}

export default async function ProjectDetailPage({ params }: { params: Promise<{ locale: string; slug: string }> }) {
  const { locale, slug } = await params;
  const result = await getProjectBySlug(slug, locale);
  // Tanto "não existe" como "não deu para saber": sem os dados do projeto não há
  // página nenhuma para mostrar. A diferença entre os dois casos aparece nas listas
  // (Tarefa 5), onde há sempre algo em volta para enquadrar o aviso.
  if (!result.ok) {
    notFound();
  }
  const project = result.data;

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      {/* De um projeto, o regresso natural é à lista, não à capa. */}
      <BackLink variant="projects" className="mb-6" />
      <h1 className="font-display text-section">{project.name}</h1>
      {project.description && (
        <p className="mt-3 font-body text-lead text-ink-soft text-pretty">{project.description}</p>
      )}

      <p className="mt-4 font-mono text-mono-data text-ink-faint">
        {project.primaryLanguage} · ★ {project.stars} · ⑂ {project.forks}
        {project.pushedAt && <> · {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>

      {project.topics.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {project.topics.map((topic) => (
            <li
              key={topic}
              className="rounded-chip border border-hairline px-2 py-1 font-mono text-[10px] uppercase tracking-[0.05em] text-ink-soft"
            >
              {topic}
            </li>
          ))}
        </ul>
      )}

      <div className="mt-6">
        <LanguageBar languages={project.languages} height={8} showLegend />
      </div>

      <div className="mt-6 flex gap-4">
        {project.repoUrl && (
          <a
            href={project.repoUrl}
            className="inline-flex items-center gap-2 rounded-pill bg-ink px-[18px] py-[11px] font-body text-[13px] font-medium text-paper hover:bg-accent"
          >
            GitHub
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        )}
        {project.homepageUrl && (
          <a
            href={project.homepageUrl}
            className="inline-flex items-center gap-2 rounded-pill border border-hairline-strong px-[18px] py-[11px] font-body text-[13px] font-medium text-ink hover:border-ink"
          >
            Live
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        )}
      </div>

      {project.readmeMarkdown && (
        <article className="prose prose-slate mt-10 max-w-[68ch]">
          <Markdown rehypePlugins={[rehypeSanitize]}>{project.readmeMarkdown}</Markdown>
        </article>
      )}
    </div>
  );
}

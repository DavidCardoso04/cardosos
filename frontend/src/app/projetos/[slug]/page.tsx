import { notFound } from "next/navigation";
import Markdown from "react-markdown";
import rehypeSanitize from "rehype-sanitize";
import { getProjectBySlug, getProjects } from "@/lib/api/client";
import { LanguageBar } from "@/components/portfolio/LanguageBar";

export async function generateStaticParams() {
  const result = await getProjects();
  return (result?.data ?? []).map((p) => ({ slug: p.slug }));
}

export async function generateMetadata({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const result = await getProjectBySlug(slug);
  if (!result) return {};
  return { title: `${result.data.name} — David Cardoso`, description: result.data.description ?? undefined };
}

export default async function ProjectDetailPage({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const result = await getProjectBySlug(slug);
  if (!result) {
    notFound();
  }
  const project = result.data;

  return (
    <div className="mx-auto max-w-[1120px] px-6 py-14">
      <h1 className="font-display text-display-lg text-ink">{project.name}</h1>
      {project.description && <p className="mt-2 text-body-lg text-ink-soft">{project.description}</p>}

      <p className="mt-4 font-mono text-mono-data text-ink-faint">
        {project.primaryLanguage} · ★ {project.stars} · ⑂ {project.forks}
        {project.pushedAt && <> · último push {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>

      {project.topics.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {project.topics.map((topic) => (
            <li key={topic} className="rounded-full border border-hairline px-3 py-1 text-xs text-ink-soft">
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
          <a href={project.repoUrl} className="text-sm font-medium text-azulejo hover:underline">
            Ver no GitHub
          </a>
        )}
        {project.homepageUrl && (
          <a href={project.homepageUrl} className="text-sm font-medium text-azulejo hover:underline">
            Ver ao vivo
          </a>
        )}
      </div>

      {project.readmeMarkdown && (
        <article className="prose prose-slate mt-10 max-w-[68ch] dark:prose-invert">
          <Markdown rehypePlugins={[rehypeSanitize]}>{project.readmeMarkdown}</Markdown>
        </article>
      )}
    </div>
  );
}

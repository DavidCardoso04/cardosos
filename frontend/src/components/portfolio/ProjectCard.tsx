"use client";

import { LocaleLink } from "@/components/layout/LocaleLink";
import type { ProjectStatus, ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { formatDate } from "@/lib/utils/duration";
import { LanguageBar } from "./LanguageBar";

type ProjectCardProps = {
  project: ProjectSummary;
  badges: Record<ProjectStatus, string>;
  /**
   * Na capa o cartão vive dentro de uma secção com h2, logo é h3. Em /projetos vem
   * logo a seguir ao h1 da página, e h3 saltaria o h2 — o Lighthouse apanha isso.
   */
  headingLevel?: 2 | 3;
};

export function ProjectCard({ project, badges, headingLevel = 3 }: ProjectCardProps) {
  const { locale } = useLocale();
  // O painel escuro so existe com excerto real; o selo depende so do estado. Um projeto
  // com estado e sem codigo mostra o selo no corpo do cartao, mais abaixo.
  const temPainel = Boolean(project.codeFile && project.codeSnippet);
  const selo = project.status ? badges[project.status] : null;
  const Heading = headingLevel === 2 ? "h2" : "h3";

  return (
    <LocaleLink
      href={`/projetos/${project.slug}`}
      className="group block overflow-hidden rounded-card border border-hairline bg-surface text-ink hover:border-ink/[0.34] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent"
    >
      {temPainel && (
        <div className="relative aspect-[16/10] overflow-hidden bg-codeblock px-[22px] py-5">
          <div className="flex items-center gap-2">
            <span aria-hidden="true" className="h-px w-3.5 bg-accent/90" />
            <span className="font-mono text-[9.5px] tracking-[0.07em] text-white/[0.6]">{project.codeFile}</span>
          </div>
          <pre className="mt-3 whitespace-pre font-mono text-mono-code text-white/[0.72]">{project.codeSnippet}</pre>
          <div
            aria-hidden="true"
            className="absolute inset-x-0 bottom-0 h-16 bg-gradient-to-b from-transparent to-codeblock"
          />
          {selo && (
            <span className="absolute right-3.5 top-3.5 rounded-chip bg-paper/[0.94] px-2 py-[5px] font-mono text-[9px] font-medium uppercase tracking-[0.1em] text-ink">
              {selo}
            </span>
          )}
          <span
            aria-hidden="true"
            className="absolute bottom-4 right-4 flex h-[42px] w-[42px] translate-y-1.5 items-center justify-center rounded-full bg-paper text-base text-ink opacity-0 transition-all duration-200 group-hover:translate-y-0 group-hover:opacity-100"
          >
            ↗
          </span>
        </div>
      )}

      {/* Sem excerto, um bloco com a mesma altura do painel: a grelha tinha um cartao com
          peso visual e dois que pareciam por acabar. O conteudo e a barra de linguagens
          ampliada — dado real, diferente em cada projeto, e nao decoracao.

          Fundo escuro igual ao do painel de codigo (2026-09-01): claro, os dois cartoes
          sem excerto continuavam a ler-se como caixas vazias ao lado do primeiro. Liso e
          sem degrade, para ser a MESMA superficie e nao uma parecida.

          As cores vem dos tokens de fundo escuro, nao das de fundo claro — o accent sobre
          o codeblock da 2.1:1 e a barra desaparecia. */}
      {!temPainel && (
        <div className="relative flex aspect-[16/10] flex-col justify-end overflow-hidden bg-codeblock px-[22px] py-5">
          {project.languages.length > 0 && (
            <div className="flex flex-col gap-2">
              {project.languages.slice(0, 3).map((lingua) => (
                <div key={lingua.name} className="flex items-center gap-2.5">
                  <span className="w-[86px] shrink-0 font-mono text-[9.5px] uppercase tracking-[0.07em] text-paper-faint">
                    {lingua.name}
                  </span>
                  <span className="h-[3px] flex-1 overflow-hidden rounded-full bg-hairline-dark">
                    <span
                      className="block h-full rounded-full bg-paper-soft"
                      style={{ width: `${Math.max(lingua.percentage, 3)}%` }}
                    />
                  </span>
                </div>
              ))}
            </div>
          )}
          {selo && (
            <span className="absolute right-3.5 top-3.5 rounded-chip bg-paper/[0.94] px-2 py-[5px] font-mono text-[9px] font-medium uppercase tracking-[0.1em] text-ink">
              {selo}
            </span>
          )}
        </div>
      )}

      <div className="px-[22px] pb-[18px] pt-5">
        <Heading className="mb-[7px] font-display text-card-title">{project.name}</Heading>
        {project.description && (
          <p className="mb-[15px] font-body text-[14px] leading-[1.5] text-ink-soft text-pretty">
            {project.description}
          </p>
        )}

        <div className="mb-4 flex flex-wrap gap-1.5">
          {project.languages.slice(0, 3).map((language) => (
            <span
              key={language.name}
              className="rounded-chip border border-hairline px-2 py-1 font-mono text-[10px] uppercase tracking-[0.05em] text-ink-soft"
            >
              {language.name}
            </span>
          ))}
        </div>

        <LanguageBar languages={project.languages} />

        <div className="mt-4 flex items-center gap-[7px] border-t border-hairline pt-3.5">
          <span aria-hidden="true" className="h-[5px] w-[5px] rounded-full bg-accent" />
          <span className="font-mono text-mono-data text-ink-soft">
            ★ {project.stars} · ⑂ {project.forks}
          </span>
          <span className="flex-1" />
          {project.pushedAt && (
            <span className="font-mono text-[10px] text-ink-ghost">
              {formatDate(project.pushedAt, locale)}
            </span>
          )}
        </div>
      </div>
    </LocaleLink>
  );
}

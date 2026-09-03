"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { Portrait } from "@/components/about/Portrait";
import { QuickFacts } from "@/components/about/QuickFacts";
import type { Experience, Profile, TechStack } from "@/lib/api/types";

export function AboutDetail({
  stack,
  unavailable = false,
  experience,
  experienceUnavailable = false,
  profile,
}: {
  stack: TechStack[];
  unavailable?: boolean;
  experience: Experience[];
  experienceUnavailable?: boolean;
  profile: Profile | null;
}) {
  const { t } = useLocale();
  const paragrafos = profile ? profile.bio.split(/\n\s*\n/).filter(Boolean) : [];
  const byCategory = Object.groupBy(stack, (item) => item.category);

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.about.label} lead={profile?.aboutLead} />

      <div className="mb-12 grid items-start gap-9 min-[900px]:grid-cols-[360px_1fr]">
        <div className="max-w-[320px] min-[900px]:max-w-none">
          <Portrait profile={profile} />
        </div>
        <QuickFacts experience={experience} profile={profile} unavailable={experienceUnavailable} />
      </div>

      <div className="flex max-w-[68ch] flex-col gap-[18px]">
        {profile ? (
          paragrafos.map((paragrafo, i) => (
            <p key={i} className="font-body text-lead text-ink/[0.82] text-pretty">
              {paragrafo}
            </p>
          ))
        ) : (
          <SourceUnavailable source="api" />
        )}
      </div>

      {profile && (profile.motivations?.length ?? 0) > 0 && (
        <div className="mt-12">
          <h2 className="font-display text-section">
            <span className="text-ink-ghost">/</span>
            {t.about.motivations.label}
          </h2>
          <div className="mt-5">
            <SourceRail label={t.about.motivations.rail} />
          </div>
          <ul className="mt-5 flex max-w-[68ch] flex-col gap-3">
            {profile.motivations.map((linha) => (
              <li key={linha} className="font-body text-lead text-ink/[0.82] text-pretty">
                {linha}
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="mt-14 border-t border-hairline pt-10">
        <h2 className="font-display text-section">
          <span className="text-ink-ghost">/</span>
          {t.stack.label}
        </h2>
        <div className="mt-5">
          <SourceRail label={t.stack.rail} />
        </div>

        {unavailable && (
          <div className="mt-8">
            <SourceUnavailable source="api" />
          </div>
        )}

        <div className="mt-8 grid grid-cols-[repeat(auto-fit,minmax(min(100%,220px),1fr))] gap-8">
          {Object.entries(byCategory).map(([category, items]) => (
            <div key={category}>
              <h3 className="mb-3 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                {t.stack.categories[category as keyof typeof t.stack.categories] ?? category}
              </h3>
              <ul className="flex flex-wrap gap-2">
                {items?.map((item) => (
                  <li
                    key={item.name}
                    // O destaque e editorial: marca-se no painel o que se domina, que nao
                    // e o mesmo que aquilo em que se escreveram mais linhas. Sem ele a
                    // seccao eram trinta chips iguais, sem hierarquia nenhuma.
                    className={
                      item.featured
                        ? "rounded-pill border border-ink bg-ink px-3.5 py-1.5 font-body text-[13px] font-semibold text-paper"
                        : "rounded-pill border border-hairline bg-surface px-3.5 py-1.5 font-body text-[13px] font-medium text-ink-soft"
                    }
                  >
                    {item.name}
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

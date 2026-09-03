"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "./PageHeader";
import { SourceRail } from "./SourceRail";

export function Colophon() {
  const { t } = useLocale();

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.colophon.label} lead={t.colophon.lead} rail={<SourceRail label={t.colophon.rail} />} />

      <ol className="relative m-0 max-w-[68ch] list-none border-l border-hairline p-0">
        {t.colophon.steps.map((step, i) => (
          <li key={step.kicker} className="relative pb-10 pl-7 last:pb-0">
            <span
              aria-hidden="true"
              className="absolute top-[0.45em] -left-px h-2 w-2 -translate-x-1/2 rounded-full bg-accent"
            />
            <p className="font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
              {String(i + 1).padStart(2, "0")} · {step.kicker}
            </p>
            <h2 className="mt-1.5 font-display text-card-title text-ink">{step.title}</h2>
            <p className="mt-2 font-body text-lead text-ink/[0.82] text-pretty">{step.body}</p>
          </li>
        ))}
      </ol>

      <div className="mt-12 max-w-[68ch] space-y-4 border-t border-hairline pt-8">
        <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.colophon.editorial}</p>
        <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.colophon.chat}</p>
      </div>
    </div>
  );
}

"use client";

import type { TechStack } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

export function StackSection({
  stack,
  unavailable = false,
}: {
  stack: TechStack[];
  unavailable?: boolean;
}) {
  const { t } = useLocale();
  // A API já devolve por sort_order global, e o groupBy preserva essa ordem —
  // por isso as linguagens vêm primeiro e o Java à cabeça.
  const byCategory = Object.groupBy(stack, (item) => item.category);

  return (
    <SectionShell id="stack" label={t.stack.label} rail={<SourceRail label={t.stack.rail} />}>
      {unavailable ? (
        <SourceUnavailable source="api" />
      ) : stack.length === 0 ? (
        <p className="font-body text-ink-soft">{t.stack.empty}</p>
      ) : (
        <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,220px),1fr))] gap-8">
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
                        ? "rounded-pill border border-accent bg-accent px-3.5 py-1.5 font-body text-[13px] font-semibold text-white"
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
      )}
    </SectionShell>
  );
}

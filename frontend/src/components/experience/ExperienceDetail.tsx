"use client";

import type { Experience } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { entryRange, formatDuration, totalExperience } from "@/lib/utils/duration";

/** Uma entrada do percurso: profissional, formação ou certificação. */
function Entrada({ entry }: { entry: Experience }) {
  const { locale, t } = useLocale();
  const certificacao = entry.kind === "CERTIFICATION";

  return (
    <div className="border-t border-hairline py-8">
      <div className="flex flex-wrap items-start justify-between gap-x-6 gap-y-3">
        <div>
          <h3 className="mb-[5px] font-display text-job-title">
            {entry.organizationUrl ? (
              <a
                href={entry.organizationUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="border-b border-hairline-strong hover:border-accent hover:text-accent"
              >
                {entry.organization}
              </a>
            ) : (
              entry.organization
            )}
          </h3>
          <p className="font-body text-[14px] leading-[1.4] text-ink-soft">{entry.role}</p>
          {entry.location && <p className="mt-1 font-mono text-mono-data text-ink-faint">{entry.location}</p>}
        </div>

        <div className="flex items-center gap-3">
          {entry.current && (
            <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
              {t.exp.nowTag}
            </span>
          )}
          {/* Certificação não tem duração nem intervalo: tem data de emissão, e às vezes
              validade. Mostrar "4 m" numa certificação era afirmar uma coisa que não existe. */}
          {certificacao ? (
            <span className="whitespace-nowrap font-mono text-[12.5px] text-ink-soft">
              {new Date(entry.startDate).toLocaleDateString(locale, { month: "short", year: "numeric" })}
            </span>
          ) : (
            <>
              <span className="rounded-chip border border-hairline px-2 py-[5px] font-mono text-[9.5px] uppercase tracking-[0.08em] text-ink-faint">
                {t.exp.kinds[entry.kind]}
              </span>
              <span className="whitespace-nowrap font-mono text-[12.5px] text-ink-soft">
                {entryRange(entry, locale)}
              </span>
              <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-ink-faint">
                {formatDuration(entry.durationMonths, locale)}
              </span>
            </>
          )}
        </div>
      </div>

      {/* Sem descrição, não se inventa texto: a entrada mostra só o que existe. */}
      {entry.description && (
        <p className="mt-4 max-w-[80ch] font-body text-[15px] leading-[1.6] text-ink/[0.82] text-pretty">
          {entry.description}
        </p>
      )}

      {entry.technologies.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {entry.technologies.map((tecnologia) => (
            <li
              key={tecnologia}
              className="rounded-pill border border-hairline bg-surface px-3 py-1 font-body text-[12.5px] text-ink-soft"
            >
              {tecnologia}
            </li>
          ))}
        </ul>
      )}

      {certificacao && (
        <div className="mt-4 flex flex-wrap items-center gap-x-5 gap-y-2 font-mono text-mono-data text-ink-faint">
          {entry.expiresAt && (
            <span>
              {t.exp.expires} {new Date(entry.expiresAt).toLocaleDateString(locale, { month: "short", year: "numeric" })}
            </span>
          )}
          {entry.credentialId && <span>{entry.credentialId}</span>}
          {entry.credentialUrl && (
            <a
              href={entry.credentialUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="border-b border-hairline-strong text-ink-soft hover:border-accent hover:text-accent"
            >
              {t.exp.verify} ↗
            </a>
          )}
        </div>
      )}
    </div>
  );
}

/** Um bloco sem entradas não se renderiza: um título seguido de nada é pior do que nada. */
function Bloco({ titulo, entradas }: { titulo: string; entradas: Experience[] }) {
  if (entradas.length === 0) return null;

  return (
    <section className="mt-10 first:mt-0">
      <h2 className="font-display text-section">
        <span className="text-ink-ghost">/</span>
        {titulo}
      </h2>
      <div className="mt-5 flex flex-col">
        {entradas.map((entry) => (
          <Entrada key={entry.id} entry={entry} />
        ))}
        <div className="border-t border-hairline" />
      </div>
    </section>
  );
}

export function ExperienceDetail({
  experiences,
  unavailable = false,
}: {
  experiences: Experience[];
  unavailable?: boolean;
}) {
  const { locale, t } = useLocale();

  const profissional = experiences.filter((e) => e.kind === "WORK" || e.kind === "INTERNSHIP");
  const formacao = experiences.filter((e) => e.kind === "EDUCATION");
  const certificacoes = experiences.filter((e) => e.kind === "CERTIFICATION");

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader
        label={t.exp.label}
        lead={t.pages.expLead}
        rail={<SourceRail label={t.exp.rail} />}
        action={
          // Sem dados, o total nao aparece: "total 0m" seria uma afirmacao falsa.
          unavailable ? undefined : (
            <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-ink-soft">
              {totalExperience(experiences, locale)}
            </span>
          )
        }
      />

      {unavailable ? (
        <SourceUnavailable source="api" />
      ) : experiences.length === 0 ? (
        <p className="font-body text-ink-soft">{t.exp.empty}</p>
      ) : (
        <>
          <Bloco titulo={t.exp.blocks.professional} entradas={profissional} />
          <Bloco titulo={t.exp.blocks.education} entradas={formacao} />
          <Bloco titulo={t.exp.blocks.certifications} entradas={certificacoes} />
        </>
      )}

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-ink-faint">{t.exp.note}</p>
    </div>
  );
}

"use client";

import type { ContributionCalendar } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

const DIAS = 21;

export type Dia = { date: string; count: number };

/**
 * Os últimos 21 dias do calendário de contribuições, do mais antigo para o mais recente.
 *
 * O calendário do GitHub traz 53 semanas e a última vem incompleta — só até hoje. Cortar
 * pelo fim resolve as duas coisas de uma vez: apanha sempre os dias que existem e nunca
 * inventa os que faltam.
 */
export function ultimosDias(calendar: ContributionCalendar): Dia[] {
  return calendar.weeks
    .flatMap((semana) => semana.contributionDays)
    .map((dia) => ({ date: dia.date, count: dia.contributionCount }))
    .slice(-DIAS);
}

/** Quatro degraus, como o GitHub: nenhum, pouco, algum, muito. */
function intensidade(count: number): string {
  if (count === 0) return "bg-hairline";
  if (count <= 2) return "bg-accent/30";
  if (count <= 5) return "bg-accent/60";
  return "bg-accent";
}

/**
 * Tira de atividade, por baixo do cartão AGORA. Três semanas e não um ano: o cartão tem
 * a largura que tem, e um ano inteiro ali dentro seriam quadrados de dois píxeis.
 */
export function ActivityStrip({ calendar }: { calendar: ContributionCalendar | null }) {
  const { locale, t } = useLocale();

  if (!calendar) {
    return (
      <div className="mt-4 max-w-[440px] flex-[1_1_340px]">
        <SourceUnavailable source="github" />
      </div>
    );
  }

  const dias = ultimosDias(calendar);
  const total = dias.reduce((soma, dia) => soma + dia.count, 0);

  return (
    <div className="mt-4 max-w-[440px] flex-[1_1_340px] rounded-card border border-hairline bg-surface px-6 py-5">
      <div className="mb-3 flex items-baseline justify-between">
        <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-ink-faint">
          {t.activity.label}
        </span>
        <span className="font-mono text-[10.5px] text-ink-soft">
          {t.activity.total.replace("{n}", String(total))}
        </span>
      </div>

      <ol className="flex flex-wrap gap-[5px]">
        {dias.map((dia) => (
          <li
            key={dia.date}
            // O título é o que dá o dado a quem passa o rato e a quem usa leitor de ecrã:
            // sem ele, isto seriam vinte e um quadrados sem significado nenhum.
            title={`${new Date(dia.date).toLocaleDateString(locale, { day: "numeric", month: "short" })} · ${dia.count}`}
            className={`h-[15px] w-[15px] rounded-[3px] ${intensidade(dia.count)}`}
          />
        ))}
      </ol>

      <p className="mt-3 font-mono text-[11px] text-ink-soft">{t.activity.note}</p>
    </div>
  );
}

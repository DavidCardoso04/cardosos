"use client";

import type { ContributionCalendar } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";

const DIAS = 45;

export type Dia = { date: string; count: number };

/**
 * Os últimos 45 dias — mês e meio — do calendário de contribuições, do mais antigo para o
 * mais recente.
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

/**
 * Quatro degraus, como o GitHub: nenhum, pouco, algum, muito.
 *
 * Os valores antigos deixavam o primeiro degrau a 1.29:1 do quadrado vazio — "zero
 * contribuicoes" e "uma ou duas" eram indistinguiveis a olho.
 *
 * No cartao escuro o azul do site nao serve: a 2.40:1 do fundo, o quadrado cheio quase
 * nao se ve e os degraus ficam a 1.2:1 uns dos outros. Daqui o azul clareado — cheio a
 * 6.47:1 do fundo, com degraus entre 1.57 e 1.86.
 */
function intensidade(count: number): string {
  if (count === 0) return "bg-paper/[0.09]";
  if (count <= 2) return "bg-[rgba(125,153,198,0.38)]";
  if (count <= 5) return "bg-[rgba(125,153,198,0.68)]";
  return "bg-[rgb(125,153,198)]";
}

/**
 * Tira de atividade, por baixo do cartão AGORA. Mês e meio e não um ano: o cartão tem a
 * largura que tem, e um ano inteiro ali dentro seriam quadrados de dois píxeis.
 */
export function ActivityStrip({ calendar }: { calendar: ContributionCalendar | null }) {
  const { locale, t } = useLocale();

  if (!calendar) {
    return (
      <div className="mt-4">
        <SourceUnavailable source="github" tone="dark" />
      </div>
    );
  }

  const dias = ultimosDias(calendar);
  const total = dias.reduce((soma, dia) => soma + dia.count, 0);

  return (
    <div className="mt-4 shrink-0 rounded-card border border-hairline-dark bg-nightfall px-6 py-4 text-paper">
      <div className="mb-2.5 flex items-baseline justify-between">
        <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-paper-faint">
          {t.activity.label}
        </span>
        <span className="font-mono text-[10.5px] text-paper-soft">
          {t.activity.total.replace("{n}", String(total))}
        </span>
      </div>

      <ol className="flex flex-wrap gap-[3px]">
        {dias.map((dia) => (
          <li
            key={dia.date}
            // O título é o que dá o dado a quem passa o rato e a quem usa leitor de ecrã:
            // sem ele, isto seriam quarenta e cinco quadrados sem significado nenhum.
            title={`${new Date(dia.date).toLocaleDateString(locale, { day: "numeric", month: "short" })} · ${dia.count}`}
            className={`h-[11px] w-[11px] rounded-[2px] ${intensidade(dia.count)}`}
          />
        ))}
      </ol>
    </div>
  );
}

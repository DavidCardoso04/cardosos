"use client";

import type { ContributionCalendar } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import { formatDate } from "@/lib/utils/duration";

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
 * Os valores antigos (0.3 / 0.6 / 1) deixavam o primeiro degrau a 1.29:1 do quadrado
 * vazio — "zero contribuicoes" e "uma ou duas" eram indistinguiveis a olho. Os degraus
 * novos separam-se o suficiente para a tira dizer alguma coisa.
 */
function intensidade(count: number): string {
  if (count === 0) return "bg-ink/[0.14]";
  if (count <= 2) return "bg-accent/55";
  if (count <= 5) return "bg-accent/85";
  return "bg-accent-deep";
}

/**
 * Tira de atividade, por baixo do cartão AGORA. Mês e meio e não um ano: o cartão tem a
 * largura que tem, e um ano inteiro ali dentro seriam quadrados de dois píxeis.
 */
export function ActivityStrip({ calendar }: { calendar: ContributionCalendar | null }) {
  const { locale, t } = useLocale();

  if (!calendar) {
    return (
      // tone="dark" porque este ramo desenha o aviso FORA do cartao branco, direto sobre
      // o fundo escuro da seccao SOBRE. Sem ele o texto sai em text-fault, que da 3.31 de
      // contraste sobre esse fundo — apanhado pelo Lighthouse a 2026-09-06. So se ve
      // quando o GitHub falha, que e a altura em que este aviso tem mesmo de se ler.
      <div className="mt-4">
        <SourceUnavailable source="github" tone="dark" />
      </div>
    );
  }

  const dias = ultimosDias(calendar);
  const total = dias.reduce((soma, dia) => soma + dia.count, 0);

  return (
    <div className="mt-4 shrink-0 rounded-card border border-hairline bg-surface text-ink px-6 py-4">
      <div className="mb-2.5 flex items-baseline justify-between">
        <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-ink-faint">
          {t.activity.label}
        </span>
        <span className="font-mono text-[10.5px] text-ink-soft">
          {t.activity.total.replace("{n}", String(total))}
        </span>
      </div>

      {/* O ano inteiro em numero, e nao em quadrados. O RF-03 pede o grafico de
          contribuicoes; a janela de 45 dias e a que carrega informacao, porque a
          atividade no GitHub comeca a 2026-08-02 e um ano desenhado seriam 340
          quadrados vazios. O total do ano fica aqui para a leitura mais estrita do
          requisito, sem mostrar o vazio. */}
      <ol className="flex flex-wrap gap-[4px]">
        {dias.map((dia) => (
          <li
            key={dia.date}
            // O título é o que dá o dado a quem passa o rato e a quem usa leitor de ecrã:
            // sem ele, isto seriam quarenta e cinco quadrados sem significado nenhum.
            title={`${formatDate(dia.date, locale, { day: "numeric", month: "short" })} · ${dia.count}`}
            className={`h-[13px] w-[13px] rounded-[3px] ${intensidade(dia.count)}`}
          />
        ))}
      </ol>

      <p className="mt-2.5 font-mono text-[10.5px] text-ink-faint">
        {t.activity.year.replace("{n}", String(calendar.totalContributions))}
      </p>
    </div>
  );
}

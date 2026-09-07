import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { ActivityStrip, ultimosDias } from "./ActivityStrip";
import type { ContributionCalendar } from "@/lib/api/types";

/**
 * O calendário do GitHub traz 53 semanas e a última vem incompleta. A tira mostra 45
 * dias — e quando não há 45, mostra os que houver em vez de inventar quadrados.
 */

function calendario(dias: number, contagem: (i: number) => number): ContributionCalendar {
  const todos = Array.from({ length: dias }, (_, i) => ({
    date: new Date(Date.UTC(2026, 7, 1 + i)).toISOString().slice(0, 10),
    contributionCount: contagem(i),
    color: "#ebedf0",
    weekday: String(i % 7),
  }));

  const semanas = [];
  for (let i = 0; i < todos.length; i += 7) {
    semanas.push({ contributionDays: todos.slice(i, i + 7) });
  }
  return { totalContributions: todos.reduce((s, d) => s + d.contributionCount, 0), weeks: semanas };
}

function renderizar(calendar: ContributionCalendar | null) {
  return render(
    <LocaleProvider locale="pt">
      <ActivityStrip calendar={calendar} />
    </LocaleProvider>,
  );
}

describe("ultimosDias", () => {
  it("corta pelo fim: fica com os 45 mais recentes", () => {
    const calendar = calendario(371, () => 1);
    const ultimoGerado = calendar.weeks.at(-1)!.contributionDays.at(-1)!.date;

    const dias = ultimosDias(calendar);

    expect(dias).toHaveLength(45);
    expect(dias.at(-1)?.date).toBe(ultimoGerado);
    expect(dias[0].date < dias[44].date).toBe(true);
  });

  it("com menos de 45 dias devolve os que existem, sem inventar", () => {
    const dias = ultimosDias(calendario(9, () => 2));

    expect(dias).toHaveLength(9);
  });
});

describe("ActivityStrip", () => {
  it("mostra um quadrado por dia e o total do mês e meio", () => {
    renderizar(calendario(56, (i) => (i < 11 ? 99 : 1)));

    expect(screen.getAllByRole("listitem")).toHaveLength(45);
    // Os 99 dos primeiros dias ficam de fora da janela: 45 dias a 1 contribuição.
    expect(screen.getByText("45 contribuições")).toBeInTheDocument();
  });

  /**
   * O total do ano vem do calendário e não da soma da janela. RF-03 pede o gráfico de
   * contribuições: a tira mostra 45 dias porque um ano desenhado seriam 340 quadrados
   * vazios, e este número responde à leitura mais estrita do requisito.
   */
  it("mostra o total do ano, que é maior do que o da janela", () => {
    // 56 dias: os 11 primeiros com 99, os restantes com 1. A janela apanha só os 45 de 1.
    renderizar(calendario(56, (i) => (i < 11 ? 99 : 1)));

    expect(screen.getByText("45 contribuições")).toBeInTheDocument();
    expect(screen.getByText("1134 no último ano")).toBeInTheDocument();
  });

  it("diz que não conseguiu ler em vez de mostrar uma tira vazia", () => {
    renderizar(null);

    expect(screen.getByRole("status")).toHaveTextContent("indisponível");
    expect(screen.queryAllByRole("listitem")).toHaveLength(0);
  });
});

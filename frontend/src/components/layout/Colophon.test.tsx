import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Colophon } from "./Colophon";

function renderColophon(locale: "pt" | "en" = "pt") {
  return render(
    <LocaleProvider locale={locale}>
      <Colophon />
    </LocaleProvider>,
  );
}

describe("Colophon", () => {
  it("mostra os quatro passos do pipeline em português", () => {
  renderColophon("pt");
  expect(screen.getByRole("heading", { name: "GitHub e WakaTime" })).toBeInTheDocument();
  expect(screen.getByRole("heading", { name: "De 2 em 2 horas, e a cada push" })).toBeInTheDocument();
  expect(screen.getByRole("heading", { name: "O Next volta a gerar o que mudou" })).toBeInTheDocument();
  expect(screen.getByRole("heading", { name: "O cartão diz o estado" })).toBeInTheDocument();
});

  it("a versão inglesa não herda títulos portugueses", () => {
    renderColophon("en");
    expect(screen.getByRole("heading", { name: "GitHub and WakaTime" })).toBeInTheDocument();
    expect(screen.queryByRole("heading", { name: "GitHub e WakaTime" })).not.toBeInTheDocument();
  });
});

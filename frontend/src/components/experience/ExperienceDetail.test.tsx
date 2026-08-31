import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { ExperienceDetail } from "./ExperienceDetail";
import type { Experience } from "@/lib/api/types";

/**
 * A página do percurso tem três blocos e um bloco vazio não se renderiza — um título
 * "Certificações" seguido de nada é pior do que não haver título.
 *
 * E uma certificação nunca mostra selo "Agora" nem duração: não é um período, é uma data.
 */

function entrada(parcial: Partial<Experience>): Experience {
  return {
    id: crypto.randomUUID(),
    kind: "WORK",
    organization: "Haitong Bank",
    organizationUrl: null,
    role: "IT Development & Application Support",
    location: null,
    startDate: "2025-10-01",
    endDate: null,
    description: null,
    technologies: [],
    credentialId: null,
    credentialUrl: null,
    expiresAt: null,
    current: true,
    professional: true,
    durationMonths: 11,
    ...parcial,
  };
}

function renderizar(experiencias: Experience[], unavailable = false) {
  return render(
    <LocaleProvider locale="pt">
      <ExperienceDetail experiences={experiencias} unavailable={unavailable} />
    </LocaleProvider>,
  );
}

describe("ExperienceDetail", () => {
  it("não renderiza o bloco de certificações quando não há nenhuma", () => {
    renderizar([entrada({})]);

    expect(screen.getByText("PERCURSO PROFISSIONAL")).toBeInTheDocument();
    expect(screen.queryByText("CERTIFICAÇÕES")).not.toBeInTheDocument();
  });

  it("separa percurso profissional, formação e certificações", () => {
    renderizar([
      entrada({}),
      entrada({ kind: "EDUCATION", organization: "Universidade Atlântica", professional: false }),
      entrada({
        kind: "CERTIFICATION",
        organization: "Oracle",
        role: "Java SE 17",
        professional: false,
        current: false,
      }),
    ]);

    expect(screen.getByText("PERCURSO PROFISSIONAL")).toBeInTheDocument();
    expect(screen.getByText("FORMAÇÃO")).toBeInTheDocument();
    expect(screen.getByText("CERTIFICAÇÕES")).toBeInTheDocument();
  });

  it("uma certificação não mostra o selo Agora nem duração", () => {
    renderizar([
      entrada({
        kind: "CERTIFICATION",
        organization: "Oracle",
        role: "Java SE 17",
        professional: false,
        current: false,
        durationMonths: 6,
      }),
    ]);

    expect(screen.queryByText("Agora")).not.toBeInTheDocument();
    expect(screen.queryByText(/^\d+\s?m$/)).not.toBeInTheDocument();
  });

  it("avisa que não conseguiu ler em vez de dizer que não há percurso", () => {
    renderizar([], true);

    expect(screen.getByRole("status")).toHaveTextContent("indisponível");
    expect(screen.queryByText("Percurso indisponível de momento.")).not.toBeInTheDocument();
  });
});

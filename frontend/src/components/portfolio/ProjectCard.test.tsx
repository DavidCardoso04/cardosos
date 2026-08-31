import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { ProjectCard } from "./ProjectCard";
import type { ProjectStatus, ProjectSummary } from "@/lib/api/types";

/**
 * O selo de estado vive dentro do painel escuro quando há excerto de código, e no corpo do
 * cartão quando não há — decisão de 2026-08-28. Um projeto sem estado marcado não mostra
 * selo nenhum, em vez de o site escolher um por ele.
 */

const BADGES: Record<ProjectStatus, string> = {
  DONE: "Terminado",
  IN_PROGRESS: "Em progresso",
  STARTING: "Em início",
  PENDING: "Pendente",
};

function projeto(parcial: Partial<ProjectSummary> = {}): ProjectSummary {
  return {
    slug: "cardosos",
    name: "CardosOS",
    description: "Portfólio auto-alimentado",
    primaryLanguage: "Java",
    languages: [{ name: "Java", percentage: 60 }],
    stars: 0,
    forks: 0,
    repoUrl: "https://github.com/DavidCardoso04/cardosos",
    homepageUrl: null,
    pushedAt: "2026-08-26T21:30:46Z",
    featured: true,
    status: null,
    codeFile: null,
    codeSnippet: null,
    ...parcial,
  };
}

function renderizar(p: ProjectSummary) {
  return render(
    <LocaleProvider locale="pt">
      <ProjectCard project={p} badges={BADGES} />
    </LocaleProvider>,
  );
}

describe("ProjectCard", () => {
  it("não mostra selo quando o projeto não tem estado marcado", () => {
    renderizar(projeto());

    for (const texto of Object.values(BADGES)) {
      expect(screen.queryByText(texto)).not.toBeInTheDocument();
    }
  });

  it("mostra o selo no corpo do cartão quando não há excerto de código", () => {
    renderizar(projeto({ status: "DONE" }));

    expect(screen.getByText("Terminado")).toBeInTheDocument();
    expect(screen.queryByText(/class |private /)).not.toBeInTheDocument();
  });

  it("mostra o painel de código e o selo quando ambos existem", () => {
    renderizar(
      projeto({
        status: "IN_PROGRESS",
        codeFile: "web/SystemStatusController.java",
        codeSnippet: "private SourceStatusDto statusFor(String source) {}",
      }),
    );

    expect(screen.getByText("web/SystemStatusController.java")).toBeInTheDocument();
    expect(screen.getByText("Em progresso")).toBeInTheDocument();
  });

  it("não mostra painel de código com ficheiro mas sem excerto", () => {
    renderizar(projeto({ codeFile: "web/Controller.java", codeSnippet: null }));

    expect(screen.queryByText("web/Controller.java")).not.toBeInTheDocument();
  });
});

import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { QuickFacts } from "./QuickFacts";
import type { Experience, Profile } from "@/lib/api/types";

/**
 * A ficha da página "Sobre" é onde o modelo de degradação honesta (P2 do Documento de
 * Design) se vê melhor: três linhas são editoriais e existem sem back-end nenhum; duas
 * vêm da base de dados e têm de ceder o lugar ao aviso quando a API não responde.
 *
 * Sem estes testes, a diferença entre "não há" e "não deu para saber" só era verificada
 * por alguém a desligar o container e a olhar para o ecrã.
 */

const PERFIL: Profile = {
  role: "Application Support & Development",
  heroLine: "linha do hero",
  bio: "primeiro parágrafo\n\nsegundo parágrafo",
  aboutLead: "entrada",
  base: "Lisboa, Portugal",
  availability: "Aberto a conversas e propostas",
  languages: "Português nativo · Inglês C1",
  photoCaption: "david cardoso · lisboa",
  photoAlt: "Retrato de David Cardoso",
  githubUrl: "https://github.com/x",
  linkedinUrl: "https://linkedin.com/in/x",
  ownerName: "David Cardoso",
  siteName: "CardosOS",
  siteUrl: "https://exemplo.invalid",
  metaTitle: "David Cardoso — Suporte",
  metaDescription: "descrição",
  motivations: [],
  beyondCode: null,
};

function experiencia(parcial: Partial<Experience>): Experience {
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

function renderizar(props: Parameters<typeof QuickFacts>[0]) {
  return render(
    <LocaleProvider locale="pt">
      <QuickFacts {...props} />
    </LocaleProvider>,
  );
}

describe("QuickFacts", () => {
  it("mostra as linhas editoriais e as que vêm da base de dados", () => {
    renderizar({ experience: [experiencia({})], profile: PERFIL });

    expect(screen.getByText("Lisboa, Portugal")).toBeInTheDocument();
    expect(screen.getByText("Aberto a conversas e propostas")).toBeInTheDocument();
    expect(
      screen.getByText("IT Development & Application Support — Haitong Bank"),
    ).toBeInTheDocument();
  });

  it("mantém as linhas editoriais quando a experiência não pôde ser lida", () => {
    renderizar({ experience: [], profile: PERFIL, unavailable: true });

    // As três editoriais são verdade sem back-end nenhum e têm de ficar...
    expect(screen.getByText("Lisboa, Portugal")).toBeInTheDocument();
    // ...e o que não se conseguiu ler diz que não se conseguiu ler.
    expect(screen.getByRole("status")).toHaveTextContent("indisponível");
  });

  it("esconde a linha em vez de dizer que não há emprego, quando a lista vem vazia", () => {
    renderizar({ experience: [], profile: PERFIL });

    expect(screen.queryByText(/Haitong/)).not.toBeInTheDocument();
    expect(screen.queryByRole("status")).not.toBeInTheDocument();
  });

  it("mostra a linha fora do código só quando o perfil a traz", () => {
    renderizar({
      experience: [experiencia({})],
      profile: { ...PERFIL, beyondCode: "música e corrida" },
    });

    expect(screen.getByText("fora do código")).toBeInTheDocument();
    expect(screen.getByText("música e corrida")).toBeInTheDocument();
  });

  it("esconde a linha fora do código quando está vazia", () => {
    renderizar({ experience: [experiencia({})], profile: PERFIL });

    expect(screen.queryByText("fora do código")).not.toBeInTheDocument();
  });

  it("escolhe a entrada atual mais recente para a linha do trabalho", () => {
    renderizar({
      experience: [
        experiencia({ organization: "Antigo", role: "Estágio", startDate: "2023-05-01" }),
        experiencia({ organization: "Recente", role: "Suporte", startDate: "2025-10-01" }),
      ],
      profile: PERFIL,
    });

    expect(screen.getByText("Suporte — Recente")).toBeInTheDocument();
    expect(screen.queryByText("Estágio — Antigo")).not.toBeInTheDocument();
  });
});

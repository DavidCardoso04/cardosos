import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { AboutDetail } from "./AboutDetail";
import type { Profile } from "@/lib/api/types";

vi.mock("./Portrait", () => ({
  Portrait: () => <div data-testid="portrait" />,
}));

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

function renderizar(profile: Profile | null) {
  return render(
    <LocaleProvider locale="pt">
      <AboutDetail stack={[]} experience={[]} profile={profile} />
    </LocaleProvider>,
  );
}

describe("AboutDetail", () => {
  it("mostra as motivações entre a ficha e a biografia", () => {
    renderizar({
      ...PERFIL,
      motivations: ["Gosto de sistemas que se aguentam.", "Prefiro código que se lê."],
    });

    expect(screen.getByText("MOTIVAÇÕES")).toBeInTheDocument();
    expect(screen.getByText("Gosto de sistemas que se aguentam.")).toBeInTheDocument();
    expect(screen.getByText("Prefiro código que se lê.")).toBeInTheDocument();
  });

  it("esconde a secção quando não há motivações", () => {
    renderizar(PERFIL);

    expect(screen.queryByText("MOTIVAÇÕES")).not.toBeInTheDocument();
  });

  it("não rebenta quando o perfil ainda não traz o campo", () => {
    // Uma resposta antiga da API, de antes de o campo existir. O delete nao serve aqui:
    // motivations e obrigatorio no Profile, e o TypeScript recusa apagar o obrigatorio.
    const { motivations, ...antigo } = PERFIL;
    void motivations;
    renderizar(antigo as Profile);

    expect(screen.queryByText("MOTIVAÇÕES")).not.toBeInTheDocument();
    expect(screen.getByText("primeiro parágrafo")).toBeInTheDocument();
  });
});

import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Hero } from "./Hero";
import type { Profile } from "@/lib/api/types";

/**
 * O nome estava escrito no JSX, partido em dois span para o efeito de contorno. Passa a
 * sair do perfil — e a divisao tem de aguentar nomes que nao sejam "Nome Apelido".
 */
function perfil(parcial: Partial<Profile> = {}): Profile {
  return {
    role: "Suporte",
    heroLine: "uma linha",
    bio: "bio",
    aboutLead: "entrada",
    base: "Lisboa",
    availability: "aberto",
    languages: "pt",
    photoCaption: "legenda",
    photoAlt: "alt",
    githubUrl: "https://github.com/x",
    linkedinUrl: "https://linkedin.com/in/x",
    ownerName: "David Cardoso",
    siteName: "CardosOS",
    siteUrl: "https://exemplo.invalid",
    metaTitle: "titulo",
    metaDescription: "descricao",
    motivations: [],
    beyondCode: null,
    ...parcial,
  };
}

function renderizar(p: Profile | null) {
  return render(
    <LocaleProvider locale="pt">
      <Hero profile={p} />
    </LocaleProvider>,
  );
}

describe("Hero", () => {
  it("parte o nome: primeira palavra com contorno, o resto cheio", () => {
    renderizar(perfil());

    const titulo = screen.getByRole("heading", { level: 1 });
    expect(titulo).toHaveTextContent("DAVID CARDOSO");
    expect(titulo.querySelector("span")).toHaveTextContent("DAVID");
  });

  it("um nome de uma palavra so nao deixa espaco a mais", () => {
    renderizar(perfil({ ownerName: "Madonna" }));

    expect(screen.getByRole("heading", { level: 1 }).textContent?.trim()).toBe("MADONNA");
  });

  it("tres palavras: so a primeira leva contorno", () => {
    renderizar(perfil({ ownerName: "Ana Sofia Marques" }));

    const titulo = screen.getByRole("heading", { level: 1 });
    expect(titulo).toHaveTextContent("ANA SOFIA MARQUES");
    expect(titulo.querySelector("span")).toHaveTextContent("ANA");
  });

  it("sem perfil nao inventa nome nenhum", () => {
    renderizar(null);

    expect(screen.getByRole("heading", { level: 1 }).textContent?.trim()).toBe("");
    expect(screen.getByRole("status")).toHaveTextContent("indisponível");
  });
});

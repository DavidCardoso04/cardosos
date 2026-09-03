import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Nav } from "./Nav";

vi.mock("next/navigation", () => ({
  usePathname: () => "/pt/sobre",
}));

describe("Nav", () => {
  it("mostra o índice e o contacto, e o nome nas sub-páginas", () => {
    render(
      <LocaleProvider locale="pt">
        <Nav projectCount={3} experienceMonths={21} siteName="David Cardoso" linkedinUrl="https://linkedin.com" />
      </LocaleProvider>,
    );

    expect(screen.getByRole("link", { name: "David Cardoso" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Sobre" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: /Projetos/ })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: /Experiência/ })).toBeInTheDocument();
    expect(screen.getAllByRole("link", { name: /Contacto/ })).toHaveLength(2);
  });
});

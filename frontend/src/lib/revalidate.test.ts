import { beforeEach, describe, expect, it, vi } from "vitest";

const revalidatePath = vi.fn();
vi.mock("next/cache", () => ({ revalidatePath: (...args: unknown[]) => revalidatePath(...args) }));

const { revalidarPaginasDeConteudo } = await import("./revalidate");

beforeEach(() => revalidatePath.mockClear());

describe("revalidarPaginasDeConteudo", () => {
  /**
   * O sitemap e o robots levam o domínio, que vem do perfil. Ficaram de fora desta lista
   * até 2026-09-04: ao mudar o domínio para cardosos.eu, as páginas passaram logo a dizer
   * o novo e o sitemap continuou a anunciar o antigo ao Google.
   */
  it("revalida o sitemap e o robots", () => {
    const caminhos = revalidarPaginasDeConteudo();

    expect(caminhos).toContain("/sitemap.xml");
    expect(caminhos).toContain("/robots.txt");
    expect(revalidatePath).toHaveBeenCalledWith("/sitemap.xml");
    expect(revalidatePath).toHaveBeenCalledWith("/robots.txt");
  });

  it("revalida as páginas de conteúdo nas duas línguas", () => {
    const caminhos = revalidarPaginasDeConteudo();

    for (const esperado of ["/pt", "/en", "/pt/sobre", "/en/projetos"]) {
      expect(caminhos).toContain(esperado);
    }
  });

  it("revalida a rota dinâmica dos projetos como página", () => {
    revalidarPaginasDeConteudo();

    expect(revalidatePath).toHaveBeenCalledWith("/pt/projetos/[slug]", "page");
  });
});

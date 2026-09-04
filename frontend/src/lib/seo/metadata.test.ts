import { afterEach, describe, expect, it, vi } from "vitest";
import type { Profile } from "@/lib/api/types";

/**
 * O build morria em CI com `TypeError: Invalid URL, input: ''` no metadataBase. A causa
 * era o `??`, que trata a cadeia vazia como valor bom: o publish.yml passa
 * NEXT_PUBLIC_SITE_URL=${{ vars... }}, e uma variavel de repositorio por definir chega
 * ao build vazia, nao ausente.
 */
async function carregarComEnv(valor: string | undefined) {
  vi.resetModules();
  if (valor === undefined) {
    vi.stubEnv("NEXT_PUBLIC_SITE_URL", "");
    delete process.env.NEXT_PUBLIC_SITE_URL;
  } else {
    vi.stubEnv("NEXT_PUBLIC_SITE_URL", valor);
  }
  return import("./metadata");
}

afterEach(() => {
  vi.unstubAllEnvs();
  vi.resetModules();
});

describe("baseDoSite", () => {
  it("cai na alternativa quando a variavel chega vazia", async () => {
    const { baseDoSite } = await carregarComEnv("");

    const base = baseDoSite(null);

    expect(base).not.toBe("");
    expect(() => new URL(base)).not.toThrow();
  });

  it("cai na alternativa quando a variavel nao existe", async () => {
    const { baseDoSite } = await carregarComEnv(undefined);

    expect(() => new URL(baseDoSite(null))).not.toThrow();
  });

  it("usa a variavel quando ela traz um valor", async () => {
    const { baseDoSite } = await carregarComEnv("https://exemplo.invalid");

    expect(baseDoSite(null)).toBe("https://exemplo.invalid");
  });

  it("o siteUrl do perfil ganha, mas nao quando esta vazio", async () => {
    const { baseDoSite } = await carregarComEnv("https://alternativa.invalid");

    expect(baseDoSite({ siteUrl: "https://perfil.invalid" } as Profile)).toBe("https://perfil.invalid");
    expect(baseDoSite({ siteUrl: "" } as unknown as Profile)).toBe("https://alternativa.invalid");
  });
});

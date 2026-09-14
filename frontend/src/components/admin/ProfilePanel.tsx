"use client";

import { useEffect, useState, type FormEvent } from "react";
import type { ProfileAdmin } from "@/lib/api/types";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { Alerta, CabecalhoSeccao, Campo, Cartao, Esqueleto, botaoPrimario, campo } from "./ui";

type Linha = { pt: keyof ProfileAdmin; en: keyof ProfileAdmin; rotulo: string; linhas?: number; dica?: string };

/** Os campos pelo sitio do site onde aparecem, com as duas linguas lado a lado. */
const GRUPOS: { titulo: string; onde: string; linhas: Linha[] }[] = [
  {
    titulo: "Apresentação",
    onde: "Topo da capa, por baixo do nome",
    linhas: [
      { pt: "rolePt", en: "roleEn", rotulo: "Cargo" },
      { pt: "heroLinePt", en: "heroLineEn", rotulo: "Linha de apresentação", linhas: 3 },
    ],
  },
  {
    titulo: "Sobre",
    onde: "Secção escura da capa e página Sobre",
    linhas: [
      { pt: "bioPt", en: "bioEn", rotulo: "Biografia", linhas: 9, dica: "Uma linha em branco separa parágrafos." },
      { pt: "aboutLeadPt", en: "aboutLeadEn", rotulo: "Entrada da página Sobre", linhas: 3 },
      {
        pt: "motivationsPt",
        en: "motivationsEn",
        rotulo: "Motivações",
        linhas: 5,
        dica: "Uma por linha. A secção desaparece da página se ficar vazia.",
      },
    ],
  },
  {
    titulo: "Ficha",
    onde: "Ficha de factos da página Sobre",
    linhas: [
      { pt: "basePt", en: "baseEn", rotulo: "Base" },
      { pt: "availabilityPt", en: "availabilityEn", rotulo: "Disponibilidade" },
      { pt: "languagesPt", en: "languagesEn", rotulo: "Línguas" },
      { pt: "beyondCodePt", en: "beyondCodeEn", rotulo: "Fora do código" },
    ],
  },
  {
    titulo: "Fotografia",
    onde: "Retrato da página Sobre. A imagem troca-se por ficheiro",
    linhas: [
      { pt: "photoCaptionPt", en: "photoCaptionEn", rotulo: "Legenda" },
      {
        pt: "photoAltPt",
        en: "photoAltEn",
        rotulo: "Texto alternativo",
        dica: "O que um leitor de ecrã lê no lugar da fotografia.",
      },
    ],
  },
  {
    titulo: "Motores de busca",
    onde: "O que os motores de busca mostram",
    linhas: [
      { pt: "metaTitlePt", en: "metaTitleEn", rotulo: "Título" },
      { pt: "metaDescriptionPt", en: "metaDescriptionEn", rotulo: "Descrição", linhas: 3 },
    ],
  },
];

function temAlteracoes(original: ProfileAdmin | null, edicoes: Partial<ProfileAdmin>): boolean {
  if (!original) return false;
  return Object.entries(edicoes).some(
    ([chave, valor]) => (original[chave as keyof ProfileAdmin] ?? "") !== (valor ?? ""),
  );
}

export function ProfilePanel({ token, onPorGuardar }: { token: string; onPorGuardar: (porGuardar: boolean) => void }) {
  const recurso = useAdminResource<ProfileAdmin>(token, "profile", "Não foi possível carregar o perfil.");
  // So as alteracoes vivem no estado; o perfil mostrado e o do servidor com elas por
  // cima. Evita copiar dados para estado num efeito, que o linter apanha.
  const [edicoes, setEdicoes] = useState<Partial<ProfileAdmin>>({});
  const [aGuardar, setAGuardar] = useState(false);
  const [guardado, setGuardado] = useState(false);
  const original = recurso.dados;
  const perfil = original ? { ...original, ...edicoes } : null;
  const porGuardar = temAlteracoes(original, edicoes);

  // Fechar ou recarregar o separador com alteracoes por guardar pede confirmacao ao browser.
  useEffect(() => {
    if (!porGuardar) return;
    const avisar = (evento: BeforeUnloadEvent) => evento.preventDefault();
    window.addEventListener("beforeunload", avisar);
    return () => window.removeEventListener("beforeunload", avisar);
  }, [porGuardar]);

  function alterar(chave: keyof ProfileAdmin, valor: string) {
    const seguintes = { ...edicoes, [chave]: valor };
    setEdicoes(seguintes);
    setGuardado(false);
    onPorGuardar(temAlteracoes(original, seguintes));
  }

  function descartar() {
    setEdicoes({});
    setGuardado(false);
    onPorGuardar(false);
  }

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    if (!perfil) return;
    setAGuardar(true);
    recurso.setErro(null);
    const res = await adminFetch<ProfileAdmin>(token, "profile", { method: "PATCH", body: perfil });
    setAGuardar(false);
    if (!res.ok) {
      recurso.setErro("Não foi possível guardar.");
      return;
    }
    // O servidor devolve o perfil gravado, que passa a ser o original.
    recurso.setDados(res.data);
    setEdicoes({});
    setGuardado(true);
    onPorGuardar(false);
  }

  const cabecalho = (
    <CabecalhoSeccao
      titulo="Perfil"
      descricao="O texto do site nas duas línguas, arrumado pelo sítio onde aparece. Guardar publica as duas."
    />
  );

  if (!perfil) {
    return (
      <div>
        {cabecalho}
        {recurso.erro ? <Alerta>{recurso.erro}</Alerta> : <Esqueleto linhas={4} />}
      </div>
    );
  }

  return (
    <form onSubmit={guardar}>
      {cabecalho}

      <div className="flex flex-col gap-5">
        {GRUPOS.map((grupo) => (
          <Cartao key={grupo.titulo} className="px-6 py-6 md:px-8 md:py-7">
            <div className="mb-6 flex flex-wrap items-baseline justify-between gap-x-6 gap-y-1">
              <h3 className="font-display text-card-title">{grupo.titulo}</h3>
              <p className="font-mono text-mono-data text-ink-faint">{grupo.onde}</p>
            </div>
            <div className="flex flex-col gap-7">
              {grupo.linhas.map(({ pt, en, rotulo: nome, linhas, dica }) => (
                <div key={pt}>
                  <div className="mb-2.5 flex flex-wrap items-baseline justify-between gap-x-4">
                    <p className="font-body text-[14px] font-semibold text-ink">{nome}</p>
                    {dica && <p className="font-body text-[12.5px] text-ink-faint">{dica}</p>}
                  </div>
                  <div className="grid gap-3 md:grid-cols-2">
                    {(
                      [
                        [pt, "Português"],
                        [en, "English"],
                      ] as const
                    ).map(([chave, lingua]) => (
                      <Campo key={chave} rotulo={lingua}>
                        {linhas ? (
                          <textarea
                            aria-label={`${nome}, ${lingua}`}
                            className={campo}
                            rows={linhas}
                            value={perfil[chave] ?? ""}
                            onChange={(e) => alterar(chave, e.target.value)}
                          />
                        ) : (
                          <input
                            aria-label={`${nome}, ${lingua}`}
                            className={campo}
                            value={perfil[chave] ?? ""}
                            onChange={(e) => alterar(chave, e.target.value)}
                          />
                        )}
                      </Campo>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </Cartao>
        ))}

        <Cartao className="px-6 py-6 md:px-8 md:py-7">
          <div className="mb-6 flex flex-wrap items-baseline justify-between gap-x-6 gap-y-1">
            <h3 className="font-display text-card-title">Site e ligações</h3>
            <p className="font-mono text-mono-data text-ink-faint">Iguais nas duas línguas</p>
          </div>
          {/* O dominio alimenta o canonical, o sitemap e o JSON-LD: com ele errado, o site
              anuncia ao Google um endereco que nao e o seu. Ficou de fora ate 2026-09-04, e
              por isso a mudanca de cardosos.dev para cardosos.eu teve de ser feita por SQL.

              type=url + pattern, verificados pelo browser ao guardar: o que aqui se escreve
              vai para href em todas as paginas publicas, e um "javascript:" guardado era um
              link executavel. */}
          <div className="grid gap-4 md:grid-cols-2">
            <Campo rotulo="Nome do site">
              <input className={campo} value={perfil.siteName ?? ""} onChange={(e) => alterar("siteName", e.target.value)} />
            </Campo>
            <Campo rotulo="Domínio" dica="Alimenta o endereço canónico, o sitemap e os dados estruturados.">
              <input
                className={campo}
                type="url"
                pattern="https?://.*"
                placeholder="https://cardosos.eu"
                value={perfil.siteUrl ?? ""}
                onChange={(e) => alterar("siteUrl", e.target.value)}
              />
            </Campo>
            <Campo rotulo="GitHub">
              <input
                className={campo}
                type="url"
                pattern="https?://.*"
                value={perfil.githubUrl}
                onChange={(e) => alterar("githubUrl", e.target.value)}
              />
            </Campo>
            <Campo rotulo="LinkedIn">
              <input
                className={campo}
                type="url"
                pattern="https?://.*"
                value={perfil.linkedinUrl}
                onChange={(e) => alterar("linkedinUrl", e.target.value)}
              />
            </Campo>
          </div>
        </Cartao>
      </div>

      {recurso.erro && (
        <div className="mt-5">
          <Alerta>{recurso.erro}</Alerta>
        </div>
      )}

      {/* A barra acompanha o fundo do ecra: num perfil com treze campos, o botao de guardar
          no fim da pagina ficava fora de vista enquanto se editava o topo. */}
      <div className="sticky bottom-4 z-10 mt-6">
        <div
          className={`flex flex-wrap items-center justify-between gap-3 rounded-card border px-5 py-3 shadow-[0_18px_40px_-20px_rgba(15,18,24,0.45)] transition-colors ${
            porGuardar ? "border-nightfall bg-nightfall text-paper" : "border-hairline bg-surface text-ink-soft"
          }`}
        >
          <p role="status" className="font-body text-[14px]">
            {porGuardar ? "Há alterações por guardar." : guardado ? "✓ Guardado e publicado no site." : "Sem alterações por guardar."}
          </p>
          <div className="flex gap-2">
            {porGuardar && (
              <button
                type="button"
                onClick={descartar}
                className="inline-flex items-center rounded-pill border border-hairline-dark px-4 py-2 font-body text-[13px] font-medium text-paper transition-colors hover:border-paper focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-paper"
              >
                Descartar
              </button>
            )}
            <button
              type="submit"
              disabled={!porGuardar || aGuardar}
              className={
                porGuardar
                  ? "inline-flex items-center rounded-pill bg-paper px-5 py-2 font-body text-[13px] font-medium text-ink transition-colors hover:bg-accent hover:text-paper focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-paper disabled:opacity-60"
                  : botaoPrimario
              }
            >
              {aGuardar ? "A guardar…" : "Guardar"}
            </button>
          </div>
        </div>
      </div>
    </form>
  );
}

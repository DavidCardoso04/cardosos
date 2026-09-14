"use client";

import { useState } from "react";
import type { ProfileAdmin } from "@/lib/api/types";
import { adminFetch, useAdminResource } from "@/lib/admin/adminApi";
import { alerta, botaoPrimario, campo, rotulo } from "./ui";

/** Cada linha é um campo com as duas línguas lado a lado. */
const CAMPOS: { pt: keyof ProfileAdmin; en: keyof ProfileAdmin; rotulo: string; linhas?: number }[] = [
  { pt: "rolePt", en: "roleEn", rotulo: "Cargo (título do hero)" },
  { pt: "heroLinePt", en: "heroLineEn", rotulo: "Linha do hero", linhas: 3 },
  { pt: "bioPt", en: "bioEn", rotulo: "Biografia", linhas: 10 },
  { pt: "aboutLeadPt", en: "aboutLeadEn", rotulo: "Entrada da página Sobre", linhas: 3 },
  { pt: "basePt", en: "baseEn", rotulo: "Base" },
  { pt: "availabilityPt", en: "availabilityEn", rotulo: "Disponibilidade" },
  { pt: "languagesPt", en: "languagesEn", rotulo: "Línguas" },
  { pt: "motivationsPt", en: "motivationsEn", rotulo: "Motivações", linhas: 6 },
  { pt: "beyondCodePt", en: "beyondCodeEn", rotulo: "Fora do código" },
  { pt: "photoCaptionPt", en: "photoCaptionEn", rotulo: "Legenda da fotografia" },
  { pt: "photoAltPt", en: "photoAltEn", rotulo: "Texto alternativo da fotografia" },
  { pt: "metaTitlePt", en: "metaTitleEn", rotulo: "Titulo para motores de busca" },
  { pt: "metaDescriptionPt", en: "metaDescriptionEn", rotulo: "Descricao para motores de busca", linhas: 3 },
];

export function ProfilePanel({ token, onPorGuardar }: { token: string; onPorGuardar: (porGuardar: boolean) => void }) {
  const recurso = useAdminResource<ProfileAdmin>(token, "profile", "Não foi possível carregar o perfil.");
  // So as alteracoes vivem no estado; o perfil mostrado e o do servidor com elas por
  // cima. Evita copiar dados para estado num efeito, que o linter apanha.
  const [edicoes, setEdicoes] = useState<Partial<ProfileAdmin>>({});
  const [aGuardar, setAGuardar] = useState(false);
  const [guardado, setGuardado] = useState(false);
  const perfil = recurso.dados ? { ...recurso.dados, ...edicoes } : null;

  function alterar(chave: keyof ProfileAdmin, valor: string) {
    setEdicoes((atual) => ({ ...atual, [chave]: valor }));
    setGuardado(false);
    onPorGuardar(true);
  }

  async function guardar() {
    if (!perfil) return;
    setAGuardar(true);
    recurso.setErro(null);
    const res = await adminFetch(token, "profile", { method: "PATCH", body: perfil });
    setAGuardar(false);
    if (!res.ok) {
      recurso.setErro("Não foi possível guardar.");
      return;
    }
    setGuardado(true);
    onPorGuardar(false);
  }

  const erro = recurso.erro;

  if (!perfil) {
    return erro ? (
      <p role="alert" className={alerta}>
        {erro}
      </p>
    ) : (
      <p className="font-body text-[14px] text-ink-faint">A carregar…</p>
    );
  }

  return (
    <div className="flex flex-col gap-6">
      {CAMPOS.map(({ pt, en, rotulo: nome, linhas }) => (
        <div key={pt}>
          <p className="mb-2 font-display text-[15px] font-semibold">{nome}</p>
          {pt === "bioPt" && (
            <p className="mb-2 font-body text-[13px] text-ink-faint">
              Uma linha em branco separa parágrafos.
            </p>
          )}
          {pt === "motivationsPt" && (
            <p className="mb-2 font-body text-[13px] text-ink-faint">
              Uma motivação por linha. A secção some da página se ficar vazia.
            </p>
          )}
          <div className="grid gap-3 sm:grid-cols-2">
            {([
              [pt, "Português"],
              [en, "English"],
            ] as const).map(([chave, lingua]) => (
              <label key={chave}>
                <span className={rotulo}>{lingua}</span>
                {linhas ? (
                  <textarea
                    className={campo}
                    rows={linhas}
                    value={perfil[chave] ?? ""}
                    onChange={(e) => alterar(chave, e.target.value)}
                  />
                ) : (
                  <input
                    className={campo}
                    value={perfil[chave] ?? ""}
                    onChange={(e) => alterar(chave, e.target.value)}
                  />
                )}
              </label>
            ))}
          </div>
        </div>
      ))}

      {/* O dominio e o nome do site nao tem versao por lingua. O dominio alimenta o
          canonical, o sitemap e o JSON-LD: com ele errado, o site anuncia ao Google um
          endereco que nao e o seu. Ficou de fora ate 2026-09-04, e por isso a mudanca
          de cardosos.dev para cardosos.eu teve de ser feita por SQL. */}
      <div>
        <p className="mb-2 font-display text-[15px] font-semibold">Site</p>
        <div className="grid gap-3 sm:grid-cols-2">
          <label>
            <span className={rotulo}>Nome do site</span>
            <input
              className={campo}
              value={perfil.siteName ?? ""}
              onChange={(e) => alterar("siteName", e.target.value)}
            />
          </label>
          <label>
            <span className={rotulo}>Dominio</span>
            <input
              className={campo}
              type="url"
              pattern="https?://.*"
              placeholder="https://cardosos.eu"
              value={perfil.siteUrl ?? ""}
              onChange={(e) => alterar("siteUrl", e.target.value)}
            />
          </label>
        </div>
      </div>

      <div>
        <p className="mb-2 font-display text-[15px] font-semibold">Links</p>
        <div className="grid gap-3 sm:grid-cols-2">
          {/* type=url + pattern: o que aqui se escreve vai para href em todas as
              paginas publicas. Um "javascript:" guardado era um link executavel. */}
          <label>
            <span className={rotulo}>GitHub</span>
            <input
              className={campo}
              type="url"
              pattern="https?://.*"
              value={perfil.githubUrl}
              onChange={(e) => alterar("githubUrl", e.target.value)}
            />
          </label>
          <label>
            <span className={rotulo}>LinkedIn</span>
            <input
              className={campo}
              type="url"
              pattern="https?://.*"
              value={perfil.linkedinUrl}
              onChange={(e) => alterar("linkedinUrl", e.target.value)}
            />
          </label>
        </div>
      </div>

      {erro && (
        <p role="alert" className={alerta}>
          {erro}
        </p>
      )}

      <div className="flex items-center gap-3">
        <button type="button" onClick={guardar} disabled={aGuardar} className={botaoPrimario}>
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
        {/* O site revalida no mesmo pedido, por isso a mensagem pode prometer isso. */}
        {guardado && <span className="font-body text-[13px] text-ink-faint">Guardado e publicado no site.</span>}
      </div>
    </div>
  );
}

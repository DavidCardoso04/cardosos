"use client";

import { useEffect, useState } from "react";
import type { ProfileAdmin } from "@/lib/api/types";

/** Cada linha é um campo com as duas línguas lado a lado. */
const CAMPOS: { pt: keyof ProfileAdmin; en: keyof ProfileAdmin; rotulo: string; linhas?: number }[] = [
  { pt: "rolePt", en: "roleEn", rotulo: "Cargo (título do hero)" },
  { pt: "heroLinePt", en: "heroLineEn", rotulo: "Linha do hero", linhas: 3 },
  { pt: "bioPt", en: "bioEn", rotulo: "Biografia", linhas: 10 },
  { pt: "aboutLeadPt", en: "aboutLeadEn", rotulo: "Entrada da página Sobre", linhas: 3 },
  { pt: "basePt", en: "baseEn", rotulo: "Base" },
  { pt: "availabilityPt", en: "availabilityEn", rotulo: "Disponibilidade" },
  { pt: "languagesPt", en: "languagesEn", rotulo: "Línguas" },
  { pt: "photoCaptionPt", en: "photoCaptionEn", rotulo: "Legenda da fotografia" },
  { pt: "photoAltPt", en: "photoAltEn", rotulo: "Texto alternativo da fotografia" },
];

const campo =
  "w-full rounded-chip border border-hairline-strong bg-surface px-3 py-2 font-body text-[14px] text-ink";
const rotulo = "mb-1 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint";

export function ProfilePanel({ token }: { token: string }) {
  const [perfil, setPerfil] = useState<ProfileAdmin | null>(null);
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [guardado, setGuardado] = useState(false);

  // A leitura vive dentro do efeito, com guarda de cancelamento: se o separador fechar a
  // meio do pedido, a resposta que chega depois nao escreve num componente desmontado.
  useEffect(() => {
    let cancelado = false;

    async function carregar() {
      const res = await fetch("/api/proxy/admin/profile", {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (cancelado) return;
      if (!res.ok) {
        setErro("Não foi possível carregar o perfil.");
        return;
      }
      const dados = await res.json();
      if (cancelado) return;
      setErro(null);
      setPerfil(dados);
    }

    carregar();
    return () => {
      cancelado = true;
    };
  }, [token]);

  function alterar(chave: keyof ProfileAdmin, valor: string) {
    setPerfil((atual) => (atual ? { ...atual, [chave]: valor } : atual));
    setGuardado(false);
  }

  async function guardar() {
    if (!perfil) return;
    setAGuardar(true);
    setErro(null);
    const res = await fetch("/api/proxy/admin/profile", {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify(perfil),
    });
    setAGuardar(false);
    if (!res.ok) {
      setErro("Não foi possível guardar.");
      return;
    }
    setGuardado(true);
  }

  if (!perfil) {
    return erro ? (
      <p role="alert" className="font-body text-[14px] text-fault">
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

      <div>
        <p className="mb-2 font-display text-[15px] font-semibold">Links</p>
        <div className="grid gap-3 sm:grid-cols-2">
          <label>
            <span className={rotulo}>GitHub</span>
            <input
              className={campo}
              value={perfil.githubUrl}
              onChange={(e) => alterar("githubUrl", e.target.value)}
            />
          </label>
          <label>
            <span className={rotulo}>LinkedIn</span>
            <input
              className={campo}
              value={perfil.linkedinUrl}
              onChange={(e) => alterar("linkedinUrl", e.target.value)}
            />
          </label>
        </div>
      </div>

      {erro && (
        <p role="alert" className="font-body text-[14px] text-fault">
          {erro}
        </p>
      )}

      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={guardar}
          disabled={aGuardar}
          className="rounded-pill border border-ink bg-ink px-4 py-2 font-body text-[13px] font-medium text-paper disabled:opacity-60"
        >
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
        {/* O site revalida no mesmo pedido, por isso a mensagem pode prometer isso. */}
        {guardado && <span className="font-body text-[13px] text-ink-faint">Guardado e publicado no site.</span>}
      </div>
    </div>
  );
}

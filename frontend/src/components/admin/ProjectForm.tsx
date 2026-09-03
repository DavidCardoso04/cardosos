"use client";

import { useState } from "react";
import type { ProjectAdmin, ProjectStatus } from "@/lib/api/types";
import { adminFetch } from "@/lib/admin/adminApi";
import { alerta, botaoPrimario, campo, rotulo } from "./ui";

const ESTADOS: { valor: ProjectStatus | ""; texto: string }[] = [
  { valor: "", texto: "Sem estado" },
  { valor: "DONE", texto: "Terminado" },
  { valor: "IN_PROGRESS", texto: "Em progresso" },
  { valor: "STARTING", texto: "Em início" },
  { valor: "PENDING", texto: "Pendente" },
];

export function ProjectForm({
  project,
  token,
  onSaved,
}: {
  project: ProjectAdmin;
  token: string;
  onSaved: () => void;
}) {
  const [estado, setEstado] = useState<ProjectStatus | "">(project.status ?? "");
  const [privado, setPrivado] = useState(project.hidden);
  const [destaque, setDestaque] = useState(project.featured);
  const [descricaoPt, setDescricaoPt] = useState(project.descriptionPt ?? "");
  const [descricaoEn, setDescricaoEn] = useState(project.descriptionEn ?? "");
  const [ficheiro, setFicheiro] = useState(project.codeFile ?? "");
  const [excerto, setExcerto] = useState(project.codeSnippet ?? "");
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function guardar() {
    setAGuardar(true);
    setErro(null);
    const res = await adminFetch(token, `projects/${project.slug}`, {
      method: "PATCH",
      // Cadeia vazia limpa o campo; null significaria "não mexer".
      body: {
        status: estado === "" ? null : estado,
        hidden: privado,
        featured: destaque,
        descriptionPt: descricaoPt,
        descriptionEn: descricaoEn,
        codeFile: ficheiro,
        codeSnippet: excerto,
      },
    });
    setAGuardar(false);
    if (!res.ok) {
      setErro("Não foi possível guardar.");
      return;
    }
    onSaved();
  }

  return (
    <div className="mt-4 flex flex-col gap-4 border-l-2 border-hairline-strong pl-4">
      <div className="flex flex-wrap gap-4">
        <label className="min-w-[180px]">
          <span className={rotulo}>Estado</span>
          <select
            className={campo}
            value={estado}
            onChange={(e) => setEstado(e.target.value as ProjectStatus | "")}
          >
            {ESTADOS.map((opcao) => (
              <option key={opcao.valor} value={opcao.valor}>
                {opcao.texto}
              </option>
            ))}
          </select>
        </label>

        <label className="flex items-center gap-2 self-end pb-2 font-body text-[14px]">
          <input type="checkbox" checked={privado} onChange={(e) => setPrivado(e.target.checked)} />
          Privado (sai do site)
        </label>

        <label className="flex items-center gap-2 self-end pb-2 font-body text-[14px]">
          <input type="checkbox" checked={destaque} onChange={(e) => setDestaque(e.target.checked)} />
          Destacado
        </label>
      </div>

      <label>
        <span className={rotulo}>Descrição (PT)</span>
        <textarea
          className={campo}
          rows={2}
          maxLength={2000}
          value={descricaoPt}
          onChange={(e) => setDescricaoPt(e.target.value)}
        />
      </label>

      <label>
        <span className={rotulo}>Descrição (EN)</span>
        <textarea
          className={campo}
          rows={2}
          maxLength={2000}
          value={descricaoEn}
          onChange={(e) => setDescricaoEn(e.target.value)}
        />
      </label>

      <label>
        <span className={rotulo}>Ficheiro do excerto</span>
        <input
          className={campo}
          maxLength={200}
          value={ficheiro}
          placeholder="web/SystemStatusController.java"
          onChange={(e) => setFicheiro(e.target.value)}
        />
      </label>

      <label>
        <span className={rotulo}>Excerto de código</span>
        <textarea
          className={`${campo} font-mono text-[13px]`}
          rows={6}
          maxLength={4000}
          value={excerto}
          onChange={(e) => setExcerto(e.target.value)}
        />
      </label>

      {erro && (
        <p role="alert" className={alerta}>
          {erro}
        </p>
      )}

      <div>
        <button type="button" onClick={guardar} disabled={aGuardar} className={botaoPrimario}>
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
      </div>
    </div>
  );
}

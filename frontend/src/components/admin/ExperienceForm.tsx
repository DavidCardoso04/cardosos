"use client";

import { useState } from "react";
import type { ExperienceAdmin, ExperienceKind } from "@/lib/api/types";

const TIPOS: { valor: ExperienceKind; texto: string }[] = [
  { valor: "WORK", texto: "Trabalho" },
  { valor: "INTERNSHIP", texto: "Estágio" },
  { valor: "EDUCATION", texto: "Formação" },
  { valor: "CERTIFICATION", texto: "Certificação" },
];

const campo =
  "w-full rounded-chip border border-hairline-strong bg-surface px-3 py-2 font-body text-[14px] text-ink";
const rotulo = "mb-1 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint";

/** Vazio no formulário significa "sem valor"; a API espera null nas datas. */
function dataOuNulo(valor: string): string | null {
  return valor === "" ? null : valor;
}

export function ExperienceForm({
  entrada,
  token,
  onSaved,
  onCancel,
}: {
  /** null cria uma entrada nova. */
  entrada: ExperienceAdmin | null;
  token: string;
  onSaved: () => void;
  onCancel: () => void;
}) {
  const [kind, setKind] = useState<ExperienceKind>(entrada?.kind ?? "WORK");
  const [organization, setOrganization] = useState(entrada?.organization ?? "");
  const [organizationUrl, setOrganizationUrl] = useState(entrada?.organizationUrl ?? "");
  const [role, setRole] = useState(entrada?.role ?? "");
  const [location, setLocation] = useState(entrada?.location ?? "");
  const [startDate, setStartDate] = useState(entrada?.startDate ?? "");
  const [endDate, setEndDate] = useState(entrada?.endDate ?? "");
  const [descriptionPt, setDescriptionPt] = useState(entrada?.descriptionPt ?? "");
  const [descriptionEn, setDescriptionEn] = useState(entrada?.descriptionEn ?? "");
  const [technologies, setTechnologies] = useState(entrada?.technologies ?? "");
  const [credentialId, setCredentialId] = useState(entrada?.credentialId ?? "");
  const [credentialUrl, setCredentialUrl] = useState(entrada?.credentialUrl ?? "");
  const [expiresAt, setExpiresAt] = useState(entrada?.expiresAt ?? "");
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  const certificacao = kind === "CERTIFICATION";

  async function guardar() {
    setAGuardar(true);
    setErro(null);

    // Os campos de credencial só vão numa certificação: a API recusa-os nas outras, e é
    // a recusa certa — apareciam no site como certificação a meio do percurso.
    const corpo = {
      kind,
      organization,
      organizationUrl,
      role,
      location,
      startDate: dataOuNulo(startDate),
      endDate: certificacao ? null : dataOuNulo(endDate),
      descriptionPt,
      descriptionEn,
      technologies,
      credentialId: certificacao ? credentialId : null,
      credentialUrl: certificacao ? credentialUrl : null,
      expiresAt: certificacao ? dataOuNulo(expiresAt) : null,
    };

    const res = await fetch(
      entrada ? `/api/proxy/admin/experience/${entrada.id}` : "/api/proxy/admin/experience",
      {
        method: entrada ? "PATCH" : "POST",
        headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
        body: JSON.stringify(corpo),
      },
    );
    setAGuardar(false);
    if (!res.ok) {
      const detalhe = await res.text();
      setErro(res.status === 400 ? `Dados inválidos. ${detalhe}` : "Não foi possível guardar.");
      return;
    }
    onSaved();
  }

  return (
    <div className="mt-4 flex flex-col gap-4 border-l-2 border-hairline-strong pl-4">
      <div className="grid gap-3 sm:grid-cols-2">
        <label>
          <span className={rotulo}>Tipo</span>
          <select className={campo} value={kind} onChange={(e) => setKind(e.target.value as ExperienceKind)}>
            {TIPOS.map((tipo) => (
              <option key={tipo.valor} value={tipo.valor}>
                {tipo.texto}
              </option>
            ))}
          </select>
        </label>
        <label>
          <span className={rotulo}>{certificacao ? "Emissor" : "Organização"}</span>
          <input className={campo} maxLength={160} value={organization} onChange={(e) => setOrganization(e.target.value)} />
        </label>
        <label>
          <span className={rotulo}>{certificacao ? "Nome da certificação" : "Cargo"}</span>
          <input className={campo} maxLength={160} value={role} onChange={(e) => setRole(e.target.value)} />
        </label>
        <label>
          <span className={rotulo}>Link da organização</span>
          <input className={campo} value={organizationUrl} onChange={(e) => setOrganizationUrl(e.target.value)} />
        </label>
        <label>
          <span className={rotulo}>Local</span>
          <input className={campo} maxLength={120} value={location} onChange={(e) => setLocation(e.target.value)} />
        </label>
        <label>
          <span className={rotulo}>{certificacao ? "Data de emissão" : "Início"}</span>
          <input type="date" className={campo} value={startDate} onChange={(e) => setStartDate(e.target.value)} />
        </label>

        {certificacao ? (
          <>
            <label>
              <span className={rotulo}>Válida até (vazio = não caduca)</span>
              <input type="date" className={campo} value={expiresAt} onChange={(e) => setExpiresAt(e.target.value)} />
            </label>
            <label>
              <span className={rotulo}>ID da credencial</span>
              <input className={campo} maxLength={120} value={credentialId} onChange={(e) => setCredentialId(e.target.value)} />
            </label>
            <label className="sm:col-span-2">
              <span className={rotulo}>URL de verificação</span>
              <input className={campo} value={credentialUrl} onChange={(e) => setCredentialUrl(e.target.value)} />
            </label>
          </>
        ) : (
          <label>
            <span className={rotulo}>Fim (vazio = a decorrer)</span>
            <input type="date" className={campo} value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </label>
        )}
      </div>

      <label>
        <span className={rotulo}>Descrição (PT)</span>
        <textarea className={campo} rows={3} maxLength={4000} value={descriptionPt} onChange={(e) => setDescriptionPt(e.target.value)} />
      </label>
      <label>
        <span className={rotulo}>Descrição (EN)</span>
        <textarea className={campo} rows={3} maxLength={4000} value={descriptionEn} onChange={(e) => setDescriptionEn(e.target.value)} />
      </label>
      <label>
        <span className={rotulo}>Tecnologias (separadas por vírgulas)</span>
        <input className={campo} maxLength={300} placeholder="Java, Spring Boot, Oracle" value={technologies} onChange={(e) => setTechnologies(e.target.value)} />
      </label>

      {erro && (
        <p role="alert" className="font-body text-[14px] text-fault">
          {erro}
        </p>
      )}

      <div className="flex gap-2">
        <button
          type="button"
          onClick={guardar}
          disabled={aGuardar}
          className="rounded-pill border border-ink bg-ink px-4 py-2 font-body text-[13px] font-medium text-paper disabled:opacity-60"
        >
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
        <button
          type="button"
          onClick={onCancel}
          className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink"
        >
          Cancelar
        </button>
      </div>
    </div>
  );
}

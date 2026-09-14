"use client";

import { useId, useState, type FormEvent } from "react";
import type { ExperienceAdmin, ExperienceKind } from "@/lib/api/types";
import { adminFetch } from "@/lib/admin/adminApi";
import { Alerta, Campo, Escolha, botaoPrimario, botaoSecundario, campo, rotulo } from "./ui";

const TIPOS: { valor: ExperienceKind; texto: string }[] = [
  { valor: "WORK", texto: "Trabalho" },
  { valor: "INTERNSHIP", texto: "Estágio" },
  { valor: "EDUCATION", texto: "Formação" },
  { valor: "CERTIFICATION", texto: "Certificação" },
];

/** Vazio no formulário significa "sem valor"; a API espera null nas datas. */
function dataOuNulo(valor: string): string | null {
  return valor === "" ? null : valor;
}

/**
 * Data que pode ficar vazia, com um botão para a apagar.
 *
 * Apagar à mão só uma parte da data (o dia, por exemplo) deixa o campo inválido com o valor
 * vazio, e o browser recusa guardar sem que o painel mostre porquê. O React também não o
 * repõe, porque para ele o valor já é vazio. O "Limpar" troca a key, e o campo volta a nascer vazio.
 */
function DataOpcional({
  texto,
  dica,
  rotuloDoBotao,
  valor,
  versao,
  onMudar,
  onLimpar,
}: {
  texto: string;
  dica: string;
  rotuloDoBotao: string;
  valor: string;
  versao: number;
  onMudar: (valor: string) => void;
  onLimpar: () => void;
}) {
  const id = useId();
  return (
    <div>
      <label htmlFor={id} className={rotulo}>
        {texto}
      </label>
      <div className="flex gap-2">
        <input key={versao} id={id} type="date" className={campo} value={valor} onChange={(e) => onMudar(e.target.value)} />
        <button type="button" onClick={onLimpar} aria-label={rotuloDoBotao} className={`${botaoSecundario} shrink-0`}>
          Limpar
        </button>
      </div>
      <span className="mt-1.5 block font-body text-[12.5px] text-ink-faint">{dica}</span>
    </div>
  );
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
  const [versaoDasDatas, setVersaoDasDatas] = useState(0);
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  const certificacao = kind === "CERTIFICATION";

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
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
      // Uma data a null quer dizer "não mexer" para a API; apagar o campo tem de o dizer.
      clearEndDate: !certificacao && endDate === "",
      clearExpiresAt: certificacao && expiresAt === "",
    };

    const res = await adminFetch(token, entrada ? `experience/${entrada.id}` : "experience", {
      method: entrada ? "PATCH" : "POST",
      body: corpo,
    });
    setAGuardar(false);
    if (!res.ok) {
      setErro(res.status === 400 ? `Dados inválidos. ${res.text}` : "Não foi possível guardar.");
      return;
    }
    onSaved();
  }

  return (
    <form onSubmit={guardar} className="flex flex-col gap-6">
      <Escolha nome={`tipo-${entrada?.id ?? "nova"}`} legenda="Tipo" opcoes={TIPOS} valor={kind} onMudar={setKind} />

      <div className="grid gap-4 md:grid-cols-2">
        <Campo rotulo={certificacao ? "Emissor" : "Organização"}>
          <input className={campo} required maxLength={160} value={organization} onChange={(e) => setOrganization(e.target.value)} />
        </Campo>
        <Campo rotulo={certificacao ? "Nome da certificação" : "Cargo"}>
          <input className={campo} required maxLength={160} value={role} onChange={(e) => setRole(e.target.value)} />
        </Campo>
        <Campo rotulo="Local">
          <input className={campo} maxLength={120} value={location} onChange={(e) => setLocation(e.target.value)} />
        </Campo>
        <Campo rotulo="Ligação da organização">
          <input
            className={campo}
            type="url"
            pattern="https?://.*"
            placeholder="https://"
            value={organizationUrl}
            onChange={(e) => setOrganizationUrl(e.target.value)}
          />
        </Campo>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <Campo rotulo={certificacao ? "Data de emissão" : "Início"}>
          <input type="date" required className={campo} value={startDate} onChange={(e) => setStartDate(e.target.value)} />
        </Campo>
        {certificacao ? (
          <>
            <DataOpcional
              texto="Válida até"
              dica="Vazia, não caduca."
              rotuloDoBotao="Limpar a validade"
              valor={expiresAt}
              versao={versaoDasDatas}
              onMudar={setExpiresAt}
              onLimpar={() => {
                setExpiresAt("");
                setVersaoDasDatas((v) => v + 1);
              }}
            />
            <Campo rotulo="ID da credencial">
              <input className={campo} maxLength={120} value={credentialId} onChange={(e) => setCredentialId(e.target.value)} />
            </Campo>
          </>
        ) : (
          <DataOpcional
            texto="Fim"
            dica="Vazio, está a decorrer."
            rotuloDoBotao="Limpar a data de fim"
            valor={endDate}
            versao={versaoDasDatas}
            onMudar={setEndDate}
            onLimpar={() => {
              setEndDate("");
              setVersaoDasDatas((v) => v + 1);
            }}
          />
        )}
      </div>

      {certificacao && (
        <Campo rotulo="URL de verificação">
          <input
            className={campo}
            type="url"
            pattern="https?://.*"
            placeholder="https://"
            value={credentialUrl}
            onChange={(e) => setCredentialUrl(e.target.value)}
          />
        </Campo>
      )}

      <div className="grid gap-4 md:grid-cols-2">
        <Campo rotulo="Descrição · Português">
          <textarea className={campo} rows={5} maxLength={4000} value={descriptionPt} onChange={(e) => setDescriptionPt(e.target.value)} />
        </Campo>
        <Campo rotulo="Descrição · English">
          <textarea className={campo} rows={5} maxLength={4000} value={descriptionEn} onChange={(e) => setDescriptionEn(e.target.value)} />
        </Campo>
      </div>

      <Campo rotulo="Tecnologias" dica="Separadas por vírgulas.">
        <input
          className={campo}
          maxLength={300}
          placeholder="Java, Spring Boot, Oracle"
          value={technologies}
          onChange={(e) => setTechnologies(e.target.value)}
        />
      </Campo>

      {erro && <Alerta>{erro}</Alerta>}

      <div className="flex flex-wrap gap-2">
        <button type="submit" disabled={aGuardar} className={botaoPrimario}>
          {aGuardar ? "A guardar…" : entrada ? "Guardar" : "Acrescentar ao percurso"}
        </button>
        <button type="button" onClick={onCancel} className={botaoSecundario}>
          Cancelar
        </button>
      </div>
    </form>
  );
}

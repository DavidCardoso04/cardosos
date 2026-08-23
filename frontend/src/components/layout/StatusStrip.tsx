"use client";

import { useEffect, useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import type { SystemStatus } from "@/lib/api/types";

/**
 * RF-10, o "elemento assinatura" do Documento de Design (§4.1): o site diz, ele próprio,
 * quando é que se atualizou sozinho pela última vez. Foi construído na Semana 1, apagado
 * no redesenho de agosto, e sem ele o argumento central do projeto não estava visível
 * em lado nenhum.
 *
 * Client Component de propósito: é a única coisa da página que quer estar fresca a cada
 * visita. No servidor ficaria presa à cache ISR de 5 minutos — precisamente aquilo que
 * esta tira existe para desmentir.
 */
export function StatusStrip() {
  const { locale, t } = useLocale();
  const [status, setStatus] = useState<SystemStatus | null>(null);
  const [falhou, setFalhou] = useState(false);

  useEffect(() => {
    let vivo = true;
    fetch("/api/proxy/system-status", { cache: "no-store" })
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(String(r.status)))))
      .then((d: SystemStatus) => vivo && setStatus(d))
      .catch(() => vivo && setFalhou(true));
    return () => {
      vivo = false;
    };
  }, []);

  // Sem resposta não se inventa estado nenhum: a tira desaparece em vez de afirmar
  // "live" sobre uma fonte que ninguém conseguiu consultar.
  if (falhou || !status || status.sources.length === 0) {
    return null;
  }

  return (
    <div className="border-t border-hairline bg-paper">
      <div className="mx-auto flex max-w-[1560px] flex-wrap items-center gap-x-6 gap-y-2 px-[clamp(20px,3.4vw,56px)] py-3">
        <span className="font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
          {t.status.title}
        </span>

        <ul className="flex flex-wrap items-center gap-x-5 gap-y-2">
          {status.sources.map((fonte) => {
            const nome = fonte.source.toLowerCase();
            const cor =
              fonte.state === "live"
                ? "bg-live"
                : fonte.state === "stale"
                  ? "bg-stale"
                  : "bg-fault";

            return (
              <li key={fonte.source} className="flex items-center gap-2">
                {/* Ponto E texto: a cor sozinha não chega para quem não a distingue
                    (§5 do Documento de Design). */}
                <span aria-hidden="true" className={`h-[6px] w-[6px] rounded-full ${cor}`} />
                <span className="font-mono text-mono-data text-ink-soft">
                  {nome} · {descrever(fonte.state, fonte.syncedAt, locale, t)}
                </span>
              </li>
            );
          })}
        </ul>
      </div>
    </div>
  );
}

function descrever(
  state: string,
  syncedAt: string | null,
  locale: string,
  t: { status: { live: string; stale: string; never: string } },
): string {
  // O `summary` que a API devolve vem sempre em português — escrito na Semana 1, antes
  // de haver inglês. O texto é montado aqui para acompanhar a língua da página.
  if (!syncedAt) return t.status.never;

  const minutos = Math.round((Date.now() - new Date(syncedAt).getTime()) / 60000);
  const formatter = new Intl.RelativeTimeFormat(locale === "en" ? "en" : "pt-PT", { numeric: "auto" });
  const quando =
    minutos < 60
      ? formatter.format(-minutos, "minute")
      : minutos < 60 * 24
        ? formatter.format(-Math.round(minutos / 60), "hour")
        : formatter.format(-Math.round(minutos / (60 * 24)), "day");

  return `${state === "stale" ? t.status.stale : t.status.live} ${quando}`;
}

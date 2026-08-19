"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";

/**
 * Aviso de fonte indisponível. P2 do Documento de Design: um bloco nunca desaparece
 * por a API falhar, e nunca finge que não há nada — diz que não conseguiu ler.
 *
 * §5 do Documento de Design: ícone, cor E texto. A cor sozinha não chega para quem
 * não a distingue.
 */
export function SourceUnavailable({ source, tone = "light" }: { source: string; tone?: "light" | "dark" }) {
  const { t } = useLocale();

  return (
    <p
      role="status"
      className={`flex items-center gap-2 font-mono text-mono-data ${
        tone === "dark" ? "text-paper-soft" : "text-fault"
      }`}
    >
      <span aria-hidden="true" className={tone === "dark" ? "text-fault" : undefined}>
        ○
      </span>
      {t.states.unavailable.replace("{source}", source)}
    </p>
  );
}

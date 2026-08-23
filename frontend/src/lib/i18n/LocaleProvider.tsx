"use client";

import { createContext, useContext, type ReactNode } from "react";
import { DICTIONARY, type Dictionary } from "./dictionary";
import type { Locale } from "./routing";

type LocaleContextValue = {
  locale: Locale;
  t: Dictionary;
};

const LocaleContext = createContext<LocaleContextValue | null>(null);

/**
 * A língua vem do URL (segmento [locale]), não de estado do cliente. Foi essa a mudança
 * da Semana 8: com estado, existia uma só página em português para o Google, e a versão
 * inglesa não era indexável nem partilhável por link.
 */
export function LocaleProvider({ locale, children }: { locale: Locale; children: ReactNode }) {
  return (
    <LocaleContext.Provider value={{ locale, t: DICTIONARY[locale] as Dictionary }}>
      {children}
    </LocaleContext.Provider>
  );
}

export function useLocale(): LocaleContextValue {
  const context = useContext(LocaleContext);
  if (!context) {
    throw new Error("useLocale tem de ser usado dentro de LocaleProvider");
  }
  return context;
}

"use client";

import { createContext, useContext, useState, type ReactNode } from "react";
import { DICTIONARY, type Dictionary, type Locale } from "./dictionary";

type LocaleContextValue = {
  locale: Locale;
  setLocale: (locale: Locale) => void;
  t: Dictionary;
};

const LocaleContext = createContext<LocaleContextValue | null>(null);

export function LocaleProvider({ children }: { children: ReactNode }) {
  const [locale, setLocale] = useState<Locale>("pt");
  return (
    <LocaleContext.Provider value={{ locale, setLocale, t: DICTIONARY[locale] as Dictionary }}>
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

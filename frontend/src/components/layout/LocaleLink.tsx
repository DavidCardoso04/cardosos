"use client";

import Link from "next/link";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { localizedPath } from "@/lib/i18n/routing";

/**
 * Link interno que nunca perde a língua em que se está. O `tsc` não deteta um href sem
 * prefixo — dava um link que atira o visitante inglês de volta ao português a meio da
 * navegação, e ninguém dava por isso até acontecer.
 */
export function LocaleLink({ href, ...props }: React.ComponentProps<typeof Link>) {
  const { locale } = useLocale();
  return <Link href={localizedPath(locale, String(href))} {...props} />;
}

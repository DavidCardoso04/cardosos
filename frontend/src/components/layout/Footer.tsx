"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { localizedPath } from "@/lib/i18n/routing";
import type { Profile } from "@/lib/api/types";
import { SocialChips } from "./SocialChips";

export function Footer({ profile }: { profile: Profile | null }) {
  const { locale, t } = useLocale();

  return (
    <footer className="border-t border-hairline bg-footer px-0 pb-[30px] pt-[clamp(40px,5vw,56px)]">
      <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
        <div className="flex flex-wrap gap-2.5 border-b border-hairline pb-11">
          <SocialChips profile={profile} />
        </div>

        <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,150px),1fr))] gap-8 pb-2 pt-10">
          {t.footer.sitemap.map((column) => (
            <div key={column.title}>
              <h2 className="mb-4 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                {column.title}
              </h2>
              <div className="flex flex-col gap-[11px]">
                {column.links.map(([name, href]) => (
                  <a
                    key={name}
                    // Os externos (GitHub) ficam como estao; os internos levam o prefixo
                    // da lingua, senao o rodape atirava o visitante ingles para /pt.
                    href={href.startsWith("/") ? localizedPath(locale, href) : href}
                    className="font-body text-[15px] font-medium text-ink hover:text-accent"
                  >
                    {name}
                  </a>
                ))}
              </div>
            </div>
          ))}
        </div>
      </div>
    </footer>
  );
}

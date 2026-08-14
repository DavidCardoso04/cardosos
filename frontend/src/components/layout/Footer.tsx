"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SOCIALS } from "@/lib/data/socials";

export function Footer() {
  const { t } = useLocale();

  return (
    <footer className="border-t border-hairline bg-footer px-0 pb-[30px] pt-[clamp(40px,5vw,56px)]">
      <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
        <div className="flex flex-wrap gap-2.5 border-b border-hairline pb-11">
          {SOCIALS.map((social) => (
            <a
              key={social.tag}
              href={social.url}
              className="flex items-center gap-2.5 rounded-pill border border-hairline bg-surface py-2 pl-2.5 pr-[15px] font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
            >
              <span
                aria-hidden="true"
                className="flex h-5 w-5 items-center justify-center rounded-chip border border-hairline-strong font-mono text-[8.5px] font-medium text-ink-soft"
              >
                {social.tag}
              </span>
              {social.name}
            </a>
          ))}
        </div>

        <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,150px),1fr))] gap-8 pb-2 pt-10">
          {t.footer.sitemap.map((column) => (
            <div key={column.title}>
              <h2 className="mb-4 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                {column.title}
              </h2>
              <div className="flex flex-col gap-[11px]">
                {column.links.map(([name, href]) => (
                  <a key={name} href={href} className="font-body text-[15px] font-medium text-ink hover:text-accent">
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

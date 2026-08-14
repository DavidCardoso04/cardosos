import type { ReactNode } from "react";

type SectionShellProps = {
  id: string;
  label: string;
  tone?: "light" | "dark";
  action?: ReactNode;
  rail?: ReactNode;
  children: ReactNode;
};

export function SectionShell({ id, label, tone = "light", action, rail, children }: SectionShellProps) {
  const isDark = tone === "dark";

  return (
    <section
      id={id}
      className={`relative scroll-mt-6 overflow-hidden pb-[clamp(64px,8.4vw,104px)] pt-[clamp(60px,8vw,96px)] ${
        isDark ? "bg-nightfall text-paper" : "border-t border-hairline"
      }`}
    >
      <div
        aria-hidden="true"
        className={`pointer-events-none absolute left-[clamp(20px,3.4vw,56px)] right-0 top-10 z-0 whitespace-nowrap font-display text-watermark ${
          isDark ? "text-paper/[0.06]" : "text-accent/[0.06]"
        }`}
      >
        {label}
      </div>

      <div className="relative z-[1] mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
        <div className="mb-4 flex items-baseline justify-between gap-6">
          <h2 className="font-display text-section">
            <span className={isDark ? "text-paper-soft" : "text-ink-ghost"}>/</span>
            {label}
          </h2>
          {action}
        </div>
        {rail && <div className="mb-6">{rail}</div>}
        {children}
      </div>
    </section>
  );
}

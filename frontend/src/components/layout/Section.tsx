import type { ReactNode } from "react";

type SectionProps = {
  id: string;
  title: string;
  rail: ReactNode;
  action?: { label: string; href: string };
  children: ReactNode;
};

export function Section({ id, title, rail, action, children }: SectionProps) {
  return (
    <section id={id} className="mx-auto max-w-[1120px] px-6 py-14 md:py-24">
      <div className="mb-6 flex items-center justify-between">
        <div className="flex flex-col gap-1">
          {rail}
          <h2 className="font-display text-display-lg text-ink">{title}</h2>
        </div>
        {action && (
          <a href={action.href} className="text-sm font-medium text-azulejo hover:underline">
            {action.label} →
          </a>
        )}
      </div>
      {children}
    </section>
  );
}

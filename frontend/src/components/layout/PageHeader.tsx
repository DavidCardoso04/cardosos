"use client";

import type { ReactNode } from "react";
import { BackLink } from "./BackLink";

type PageHeaderProps = {
  label: string;
  lead?: string;
  rail?: ReactNode;
  action?: ReactNode;
};

export function PageHeader({ label, lead, rail, action }: PageHeaderProps) {
  return (
    <div className="mb-10">
      <BackLink className="mb-6" />

      <div className="flex flex-wrap items-baseline justify-between gap-x-6 gap-y-3">
        <h1 className="font-display text-section">
          <span className="text-ink-ghost">/</span>
          {label}
        </h1>
        {action}
      </div>

      {lead && <p className="mt-3 max-w-[62ch] font-body text-lead text-ink-soft text-pretty">{lead}</p>}
      {rail && <div className="mt-5">{rail}</div>}
    </div>
  );
}

"use client";

import { useEffect, useState } from "react";
import type { SourceStatus, SystemStatus } from "@/lib/api/types";

const STATE_ICON: Record<SourceStatus["state"], string> = {
  live: "●",
  stale: "◐",
  fault: "○",
};

const STATE_COLOR: Record<SourceStatus["state"], string> = {
  live: "text-live",
  stale: "text-stale",
  fault: "text-fault",
};

export function StatusStrip() {
  const [status, setStatus] = useState<SystemStatus | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        const res = await fetch("/api/proxy/system-status");
        if (!res.ok) return;
        const body: SystemStatus = await res.json();
        if (!cancelled) setStatus(body);
      } catch {
        // P2: falha de rede não deve derrubar a tira — mantém o último estado conhecido
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, []);

  if (!status) {
    return <div className="h-10 w-full animate-pulse bg-faience" aria-hidden="true" />;
  }

  return (
    <div className="flex h-10 w-full items-center gap-6 overflow-x-auto border-b border-hairline bg-panel px-6 font-mono text-mono-data text-ink-soft">
      {status.sources.map((source, i) => (
        <span
          key={source.source}
          className="flex shrink-0 items-center gap-1.5 opacity-0"
          style={{ animation: `status-strip-resolve 220ms var(--ease-out-cardosos) ${i * 90}ms forwards` }}
        >
          <span className={STATE_COLOR[source.state]} aria-hidden="true">
            {STATE_ICON[source.state]}
          </span>
          {source.source.toLowerCase()} · {source.summary}
        </span>
      ))}
    </div>
  );
}

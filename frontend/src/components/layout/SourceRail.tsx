type SourceRailProps =
  | { kind: "editorial" }
  | { kind: "synced"; source: string; syncedAt: string | null };

export function SourceRail(props: SourceRailProps) {
  if (props.kind === "editorial") {
    return <span className="font-mono text-mono-label uppercase text-ink-faint">editorial</span>;
  }

  const relative = props.syncedAt ? relativeLabel(props.syncedAt) : "nunca sincronizado";

  return (
    <span className="font-mono text-mono-label uppercase text-ink-faint">
      src: {props.source.toLowerCase()} · {relative}
    </span>
  );
}

function relativeLabel(iso: string): string {
  const diffMs = Date.now() - new Date(iso).getTime();
  const diffMin = Math.round(diffMs / 60000);
  if (diffMin < 1) return "agora";
  if (diffMin < 60) return `há ${diffMin} min`;
  const diffHours = Math.round(diffMin / 60);
  if (diffHours < 24) return `há ${diffHours} h`;
  const diffDays = Math.round(diffHours / 24);
  return `há ${diffDays} d`;
}

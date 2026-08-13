export function StatCard({ label, value, context }: { label: string; value: string | number; context?: string }) {
  return (
    <div className="flex flex-col gap-1 rounded-lg border border-hairline bg-surface p-5">
      <span className="font-mono text-mono-label uppercase text-ink-faint">{label}</span>
      <span className="font-display text-display-md text-ink">{value}</span>
      {context && <span className="font-mono text-mono-data text-ink-soft">{context}</span>}
    </div>
  );
}

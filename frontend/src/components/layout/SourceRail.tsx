export function SourceRail({ label, tone = "light" }: { label: string; tone?: "light" | "dark" }) {
  const color = tone === "dark" ? "text-paper-faint" : "text-ink-faint";
  const line = tone === "dark" ? "bg-paper-faint/60" : "bg-hairline-strong";

  return (
    <div className={`flex items-center gap-2 font-mono text-mono-label uppercase ${color}`}>
      <span aria-hidden="true" className={`h-px w-5 ${line}`} />
      {label}
    </div>
  );
}

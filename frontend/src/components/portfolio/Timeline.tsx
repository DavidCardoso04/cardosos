import { EXPERIENCE } from "@/lib/data/experience";

export function Timeline() {
  return (
    <ol className="flex flex-col gap-6">
      {EXPERIENCE.map((entry, i) => (
        <li key={i} className="flex flex-col gap-1">
          <p className="font-mono text-mono-data text-ink-faint">{entry.period}</p>
          <p className="font-display text-display-md text-ink">{entry.role}</p>
          <p className="text-body-sm text-ink-soft">{entry.organization}</p>
          <p className="text-body-sm text-ink-soft">{entry.description}</p>
        </li>
      ))}
    </ol>
  );
}

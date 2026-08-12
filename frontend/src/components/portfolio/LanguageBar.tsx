import type { LanguageShare } from "@/lib/api/types";
import { languageColor } from "@/lib/utils/languageColors";

type LanguageBarProps = {
  languages: LanguageShare[];
  height?: number;
  showLegend?: boolean;
};

export function LanguageBar({ languages, height = 4, showLegend = false }: LanguageBarProps) {
  if (languages.length === 0) {
    return <div className="h-1 w-full rounded-full bg-faience" style={{ height }} />;
  }

  const label = languages.map((l) => `${l.name} ${l.percentage}%`).join(", ");

  return (
    <div>
      <div role="img" aria-label={`Linguagens: ${label}`} className="flex w-full overflow-hidden rounded-full" style={{ height }}>
        {languages.map((l) => (
          <div key={l.name} style={{ width: `${l.percentage}%`, backgroundColor: languageColor(l.name) }} />
        ))}
      </div>
      {showLegend && (
        <ul className="mt-2 flex flex-wrap gap-x-4 gap-y-1 font-mono text-mono-data text-ink-soft">
          {languages.map((l) => (
            <li key={l.name} className="flex items-center gap-1.5">
              <span className="inline-block h-2 w-2 rounded-full" style={{ backgroundColor: languageColor(l.name) }} />
              {l.name} {l.percentage}%
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

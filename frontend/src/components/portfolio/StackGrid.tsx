import { STACK } from "@/lib/data/stack";

const CATEGORY_LABEL: Record<string, string> = {
  LANGUAGE: "Linguagens",
  FRAMEWORK: "Frameworks",
  DATABASE: "Bases de dados",
  TOOL: "Ferramentas",
  CLOUD: "Cloud",
};

export function StackGrid() {
  const byCategory = Object.groupBy(STACK, (item) => item.category);

  return (
    <div className="flex flex-col gap-4">
      {Object.entries(byCategory).map(([category, items]) => (
        <div key={category}>
          <h4 className="mb-2 font-mono text-mono-label uppercase text-ink-faint">
            {CATEGORY_LABEL[category] ?? category}
          </h4>
          <ul className="flex flex-wrap gap-2">
            {items?.map((item) => (
              <li key={item.name} className="rounded-full border border-hairline px-3 py-1 text-sm text-ink">
                {item.name}
              </li>
            ))}
          </ul>
        </div>
      ))}
    </div>
  );
}

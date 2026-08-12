const LANGUAGE_COLORS: Record<string, string> = {
  Java: "#b07219",
  TypeScript: "#3178c6",
  JavaScript: "#f1e05a",
  Python: "#3572A5",
  Go: "#00ADD8",
  Rust: "#dea584",
  HTML: "#e34c26",
  CSS: "#563d7c",
  Shell: "#89e051",
};

const FALLBACK_COLOR = "#8a8a8a";

export function languageColor(name: string): string {
  return LANGUAGE_COLORS[name] ?? FALLBACK_COLOR;
}

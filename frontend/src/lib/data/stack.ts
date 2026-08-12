export type StackItem = { name: string; category: "LANGUAGE" | "FRAMEWORK" | "DATABASE" | "TOOL" | "CLOUD" };

// Conteúdo editorial estático — liga-se a portfolio_tech_stack quando o painel
// admin (Semana 4+) existir para o gerir. Editar aqui diretamente até lá.
export const STACK: StackItem[] = [
  { name: "Java", category: "LANGUAGE" },
  { name: "TypeScript", category: "LANGUAGE" },
  { name: "Spring Boot", category: "FRAMEWORK" },
  { name: "Next.js", category: "FRAMEWORK" },
  { name: "PostgreSQL", category: "DATABASE" },
  { name: "Docker", category: "TOOL" },
];

export type ExperienceEntry = {
  kind: "WORK" | "EDUCATION" | "CERTIFICATION";
  organization: string;
  role: string;
  period: string;
  description: string;
};

// Conteúdo editorial estático — mesma nota de stack.ts.
export const EXPERIENCE: ExperienceEntry[] = [
  {
    kind: "EDUCATION",
    organization: "A preencher",
    role: "A preencher",
    period: "presente",
    description: "Atualizar com o percurso real antes de publicar.",
  },
];

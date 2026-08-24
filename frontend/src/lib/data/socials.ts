export type Social = {
  tag: string;
  name: string;
  /** null enquanto não houver perfil público a apontar — o chip aparece, mas não é clicável. */
  url: string | null;
};

// Conteúdo editorial estático.
export const SOCIALS: Social[] = [
  { tag: "gh", name: "GitHub", url: "https://github.com/DavidCardoso04" },
  { tag: "in", name: "LinkedIn", url: "https://www.linkedin.com/in/david-cardoso04" },
];

export const LINKEDIN_URL = "https://www.linkedin.com/in/david-cardoso04";
export const GITHUB_URL = "https://github.com/DavidCardoso04";

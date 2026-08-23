export type Social = {
  tag: string;
  name: string;
  /** null enquanto não houver perfil público a apontar — o chip aparece, mas não é clicável. */
  url: string | null;
};

// Conteúdo editorial estático.
export const SOCIALS: Social[] = [
  { tag: "gh", name: "GitHub", url: "https://github.com/DavidCardoso04" },
  { tag: "in", name: "LinkedIn", url: "https://www.linkedin.com/in/davidcardoso" },
  { tag: "sp", name: "Spotify", url: null },
  { tag: "st", name: "Strava", url: null },
];

export const LINKEDIN_URL = "https://www.linkedin.com/in/davidcardoso";
export const GITHUB_URL = "https://github.com/DavidCardoso04";

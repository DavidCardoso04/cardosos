import type { Profile } from "@/lib/api/types";

type Social = { tag: string; name: string; url: string | null };

/**
 * Os links vinham de um ficheiro estatico. Passam a vir do perfil: sao identidade, e
 * quem adota o projeto tem de os poder mudar no painel.
 */
function chipsDoPerfil(profile: Profile | null): Social[] {
  return [
    { tag: "gh", name: "GitHub", url: profile?.githubUrl || null },
    { tag: "in", name: "LinkedIn", url: profile?.linkedinUrl || null },
  ];
}

const SHELL =
  "flex items-center gap-2.5 rounded-pill border border-hairline bg-surface py-2 pl-2.5 pr-[15px] font-body text-[13px] font-medium";

function Tag({ tag }: { tag: string }) {
  return (
    <span
      aria-hidden="true"
      className="flex h-5 w-5 items-center justify-center rounded-chip border border-hairline-strong font-mono text-[8.5px] font-medium text-ink-soft"
    >
      {tag}
    </span>
  );
}

function Chip({ social, minWidth }: { social: Social; minWidth?: boolean }) {
  const width = minWidth ? "min-w-[148px]" : "";

  // Sem URL: fica um <span>, não um link.
  // Um <a> sem href não é focável nem anunciado como ligação, e um href inventado dava 404.
  if (!social.url) {
    return (
      <span className={`${SHELL} ${width} text-ink-faint`}>
        <Tag tag={social.tag} />
        {social.name}
      </span>
    );
  }

  return (
    <a href={social.url} className={`${SHELL} ${width} text-ink hover:border-accent hover:text-accent`}>
      <Tag tag={social.tag} />
      {social.name}
    </a>
  );
}

export function SocialChips({
  profile,
  minWidth = false,
}: {
  profile: Profile | null;
  minWidth?: boolean;
}) {
  return (
    <>
      {chipsDoPerfil(profile).map((social) => (
        <Chip key={social.tag} social={social} minWidth={minWidth} />
      ))}
    </>
  );
}

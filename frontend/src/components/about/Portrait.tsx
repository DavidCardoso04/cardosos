"use client";

import Image from "next/image";
// Nome fixo e documentado em docs/ADOTAR.md: quem adota o projeto substitui o
// ficheiro e nao mexe em codigo.
import retrato from "../../../public/retrato.jpg";
import type { Profile } from "@/lib/api/types";

/**
 * Import estático de propósito: o Next passa a saber as dimensões reais e gera o desfoque
 * de carregamento, portanto o espaço fica reservado e a página não salta.
 */
export function Portrait({ profile }: { profile: Profile | null }) {
  return (
    <figure className="m-0">
      <Image
        src={retrato}
        alt={profile?.photoAlt ?? ""}
        sizes="(min-width: 900px) 360px, 100vw"
        placeholder="blur"
        // Está acima da dobra e é o maior elemento da página — em `lazy` o retrato só
        // começava a carregar depois de o browser o descobrir no corpo.
        loading="eager"
        className="w-full rounded-card border border-hairline object-cover"
      />
      <figcaption className="mt-3 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
        {profile?.photoCaption}
      </figcaption>
    </figure>
  );
}

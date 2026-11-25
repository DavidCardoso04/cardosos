"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import type { Profile } from "@/lib/api/types";
import { ContactForm } from "@/components/contact/ContactForm";

/**
 * Secção final da capa. Até 2026-08-25 era um botão que atirava o visitante para o
 * LinkedIn — ou seja, mandava-o para fora do site no momento em que ele decidia falar.
 *
 * Agora escreve-se aqui: o formulário é o mesmo do /contacto, com variante escura e sem
 * o campo de assunto. A mensagem vai para a base de dados e para o email, e aparece no
 * painel de administração. O LinkedIn fica como link secundário — há quem prefira ver o
 * perfil antes de escrever.
 */
export function CtaSection({ profile }: { profile: Profile | null }) {
  const { t } = useLocale();

  return (
    <section id="contacto" className="relative overflow-hidden bg-nightfall pb-[clamp(86px,11vw,132px)] pt-[clamp(84px,11vw,128px)] text-center text-paper">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-x-0 top-14 z-0 whitespace-nowrap text-center font-display text-watermark text-paper/[0.06]"
      >
        {t.cta.label}
      </div>

      <div className="relative z-[1] mx-auto max-w-[1000px] px-[clamp(20px,3.4vw,56px)]">
        <h2 className="mb-3 font-display text-cta text-balance">{t.cta.title}</h2>
        <p className="mb-9 font-body text-lead text-paper-soft text-pretty">{t.cta.lead}</p>

        <ContactForm tone="dark" compact />

        <p className="mt-9 font-mono text-[12px] tracking-[0.02em] text-paper-faint">
          <a href={profile?.linkedinUrl ?? "#"} className="border-b border-hairline-dark pb-0.5 hover:text-paper">
            {t.cta.secondary}
          </a>
        </p>
      </div>
    </section>
  );
}

import { getExperience, getProfile, getStack, isUnreachable } from "@/lib/api/client";
import { AboutDetail } from "@/components/about/AboutDetail";
import { perfilParaSeo, tituloDaPagina } from "@/lib/seo/metadata";

/** Titulo com o nome do site, que vem do perfil — ate 2026-08-31 estava escrito aqui. */
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const perfil = await perfilParaSeo(locale);
  return { title: tituloDaPagina(locale === "en" ? "About" : "Sobre", perfil) };
}

export default async function AboutPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  // Em paralelo: são leituras independentes e não vale a pena somar latências.
  const [stackResult, experienceResult, profileResult] = await Promise.all([
    getStack(),
    getExperience(locale),
    getProfile(locale),
  ]);

  return (
    <AboutDetail
      stack={stackResult.ok ? stackResult.data : []}
      unavailable={isUnreachable(stackResult)}
      experience={experienceResult.ok ? experienceResult.data : []}
      experienceUnavailable={isUnreachable(experienceResult)}
      profile={profileResult.ok ? profileResult.data : null}
    />
  );
}

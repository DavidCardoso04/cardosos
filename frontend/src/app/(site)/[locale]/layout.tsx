import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { getExperience, getProfile, getProjects } from "@/lib/api/client";
import { professionalMonths } from "@/lib/utils/duration";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { DICTIONARY } from "@/lib/i18n/dictionary";
import { DEFAULT_LOCALE, LOCALES, isLocale } from "@/lib/i18n/routing";
import { Nav } from "@/components/layout/Nav";
import { Footer } from "@/components/layout/Footer";
import { ChatDock } from "@/components/chat/ChatDock";
import { StructuredData } from "@/components/seo/StructuredData";
import { baseDoSite, perfilParaSeo } from "@/lib/seo/metadata";
import "../../globals.css";

export function generateStaticParams() {
  return LOCALES.map((locale) => ({ locale }));
}

export async function generateMetadata({
  params,
}: {
  params: Promise<{ locale: string }>;
}): Promise<Metadata> {
  const { locale } = await params;
  const t = DICTIONARY[isLocale(locale) ? locale : DEFAULT_LOCALE];
  const perfilSeo = await perfilParaSeo(locale);

  // O titulo e a descricao do site vinham do dicionario. Passam a vir do perfil, com o
  // dicionario como queda para o build correr sem back-end.
  const titulo = perfilSeo?.metaTitle ?? t.meta.title;
  const descricao = perfilSeo?.metaDescription ?? t.meta.description;

  const outro = locale === "en" ? "pt" : "en";

  return {
    metadataBase: new URL(baseDoSite(perfilSeo)),
    title: titulo,
    description: descricao,
    alternates: {
      canonical: `/${locale}`,
      // hreflang: sem isto, o Google trata as duas versoes como conteudo duplicado e
      // escolhe uma delas sozinho — normalmente a que menos interessa.
      languages: { pt: "/pt", en: "/en", "x-default": "/pt" },
    },
    openGraph: {
      type: "website",
      url: `/${locale}`,
      title: titulo,
      description: descricao,
      locale: locale === "en" ? "en_US" : "pt_PT",
      alternateLocale: outro === "en" ? "en_US" : "pt_PT",
    },
    twitter: { card: "summary_large_image", title: titulo, description: descricao },
  };
}

export default async function LocaleLayout({
  children,
  params,
}: {
  children: React.ReactNode;
  params: Promise<{ locale: string }>;
}) {
  const { locale } = await params;
  // Sem isto, /xx renderizava com o dicionário português e devolvia 200 — uma página
  // válida para um idioma que não existe, e indexável.
  if (!isLocale(locale)) {
    notFound();
  }

  // O contador do nav mostra o número real de projetos. Sem try/catch de propósito:
  // getProjects() nunca lança (ver lib/api/client.ts) — devolve { ok: false } se o
  // back-end não responder, e o contador fica a "—" em vez de derrubar o layout.
  const [projectsResult, experienceResult, profileResult] = await Promise.all([
    getProjects(),
    getExperience(locale),
    getProfile(locale),
  ]);
  const profile = profileResult.ok ? profileResult.data : null;
  const projectCount = projectsResult.ok ? projectsResult.data.length : null;
  // Só WORK e INTERNSHIP contam — ver professionalMonths(). Com formação incluída o
  // badge diria 8a 8m em vez de 1a 9m.
  const experienceMonths = experienceResult.ok ? professionalMonths(experienceResult.data) : null;

  return (
    <html lang={locale} className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <StructuredData locale={locale} profile={profile} />
        <LocaleProvider locale={locale}>
          {/* Coluna com a altura do ecrã e o main a esticar: em páginas curtas
              (/projetos, /contacto) o rodapé encosta ao fundo em vez de ficar a meio
              com um vazio branco por baixo. Os elementos absolutos do Nav e o ChatDock
              fixo estão fora do fluxo, por isso não contam como itens do flex. */}
          <div className="relative flex min-h-dvh flex-col overflow-x-hidden">
            <Nav
              projectCount={projectCount}
              experienceMonths={experienceMonths}
              siteName={profile?.siteName ?? null}
              linkedinUrl={profile?.linkedinUrl ?? null}
            />
            <main id="conteudo" className="flex-1">{children}</main>
            <Footer profile={profile} />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}

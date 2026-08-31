import { ContactPageContent } from "@/components/contact/ContactPageContent";
import { perfilParaSeo, tituloDaPagina } from "@/lib/seo/metadata";

/** Titulo com o nome do site, que vem do perfil — ate 2026-08-31 estava escrito aqui. */
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const perfil = await perfilParaSeo(locale);
  return { title: tituloDaPagina(locale === "en" ? "Contact" : "Contacto", perfil) };
}

export default function ContactPage() {
  return <ContactPageContent />;
}

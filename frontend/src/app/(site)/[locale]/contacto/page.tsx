import { ContactPageContent } from "@/components/contact/ContactPageContent";
import { metadadosDaPagina } from "@/lib/seo/metadata";

export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return metadadosDaPagina(locale, "contact", "/contacto");
}

export default function ContactPage() {
  return <ContactPageContent />;
}

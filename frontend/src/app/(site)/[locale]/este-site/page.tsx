import { Colophon } from "@/components/layout/Colophon";
import { metadadosDaPagina } from "@/lib/seo/metadata";

export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  return metadadosDaPagina(locale, "colophon", "/este-site");
}

export default function ColophonPage() {
  return <Colophon />;
}

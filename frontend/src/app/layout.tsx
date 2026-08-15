import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { getProjects } from "@/lib/api/client";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Nav } from "@/components/layout/Nav";
import { Footer } from "@/components/layout/Footer";
import { ChatDock } from "@/components/chat/ChatDock";
import "./globals.css";

export const metadata: Metadata = {
  title: "David Cardoso",
  description: "Application Support & Development. Este site atualiza-se sozinho.",
};

// O contador do nav mostra o número real de projetos. O try/catch é obrigatório aqui:
// sem ele, o back-end em baixo derrubaria o layout e com ele o site inteiro, incluindo
// as páginas que nem dependem da API (P2 — uma falha de API nunca esconde a página).
async function countProjects(): Promise<number> {
  try {
    const result = await getProjects();
    return result?.data.length ?? 0;
  } catch {
    return 0;
  }
}

export default async function RootLayout({ children }: { children: React.ReactNode }) {
  const projectCount = await countProjects();

  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider>
          <div className="relative overflow-x-hidden">
            <Nav projectCount={projectCount} />
            <main id="conteudo">{children}</main>
            <Footer />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}

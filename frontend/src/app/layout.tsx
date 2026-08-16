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

export default async function RootLayout({ children }: { children: React.ReactNode }) {
  // O contador do nav mostra o número real de projetos. Sem try/catch de propósito:
  // getProjects() nunca lança (ver lib/api/client.ts) — devolve null se o back-end
  // não responder, e o contador fica a 0 em vez de derrubar o layout e o site inteiro.
  const result = await getProjects();
  const projectCount = result?.data.length ?? 0;

  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider>
          {/* Coluna com a altura do ecrã e o main a esticar: em páginas curtas
              (/projetos, /contacto) o rodapé encosta ao fundo em vez de ficar a meio
              com um vazio branco por baixo. Os elementos absolutos do Nav e o ChatDock
              fixo estão fora do fluxo, por isso não contam como itens do flex. */}
          <div className="relative flex min-h-dvh flex-col overflow-x-hidden">
            <Nav projectCount={projectCount} />
            <main id="conteudo" className="flex-1">{children}</main>
            <Footer />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}

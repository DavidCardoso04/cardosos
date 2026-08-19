import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { getExperience, getProjects } from "@/lib/api/client";
import { professionalMonths } from "@/lib/utils/duration";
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
  // getProjects() nunca lança (ver lib/api/client.ts) — devolve { ok: false } se o
  // back-end não responder, e o contador fica a 0 em vez de derrubar o layout inteiro.
  const [projectsResult, experienceResult] = await Promise.all([getProjects(), getExperience()]);
  const projectCount = projectsResult.ok ? projectsResult.data.length : null;
  // Só WORK e INTERNSHIP contam — ver professionalMonths(). Com formação incluída o
  // badge diria 8a 8m em vez de 1a 9m.
  const experienceMonths = experienceResult.ok ? professionalMonths(experienceResult.data) : null;

  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider>
          {/* Coluna com a altura do ecrã e o main a esticar: em páginas curtas
              (/projetos, /contacto) o rodapé encosta ao fundo em vez de ficar a meio
              com um vazio branco por baixo. Os elementos absolutos do Nav e o ChatDock
              fixo estão fora do fluxo, por isso não contam como itens do flex. */}
          <div className="relative flex min-h-dvh flex-col overflow-x-hidden">
            <Nav projectCount={projectCount} experienceMonths={experienceMonths} />
            <main id="conteudo" className="flex-1">{children}</main>
            <Footer />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}

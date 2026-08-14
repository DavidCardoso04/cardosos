import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Nav } from "@/components/layout/Nav";
import { Footer } from "@/components/layout/Footer";
import { ChatDock } from "@/components/chat/ChatDock";
import "./globals.css";

export const metadata: Metadata = {
  title: "David Cardoso",
  description: "Application Support & Development. Este site atualiza-se sozinho.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider>
          <div className="relative overflow-x-hidden">
            <Nav />
            <main id="conteudo">{children}</main>
            <Footer />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}

import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { Header } from "@/components/layout/Header";
import { Footer } from "@/components/layout/Footer";
import { StatusStrip } from "@/components/layout/StatusStrip";
import "./globals.css";

export const metadata: Metadata = {
  title: "David Cardoso",
  description: "Portfólio auto-alimentado.",
};

const themeInitScript = `
(function() {
  try {
    var stored = localStorage.getItem('cardosos-theme');
    var theme = stored || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
    document.documentElement.setAttribute('data-theme', theme);
  } catch (e) {}
})();
`;

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`} suppressHydrationWarning>
      <head>
        <script dangerouslySetInnerHTML={{ __html: themeInitScript }} />
      </head>
      <body className="flex min-h-screen flex-col">
        <Header />
        <StatusStrip />
        <main className="flex-1">{children}</main>
        <Footer />
      </body>
    </html>
  );
}

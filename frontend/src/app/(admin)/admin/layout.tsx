import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import "../../globals.css";

/**
 * O painel tem raiz própria (grupo de rotas) porque vive fora do prefixo de língua: é
 * uma ferramenta interna, não conteúdo indexável. Sem nav nem chat — quem entra aqui
 * veio para editar, e o BackLink chega para sair.
 */
export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider locale="pt">
          <main id="conteudo">{children}</main>
        </LocaleProvider>
      </body>
    </html>
  );
}

import { NextResponse, type NextRequest } from "next/server";
import { DEFAULT_LOCALE, hasLocalePrefix } from "@/lib/i18n/routing";

// Chamava-se middleware.ts: o Next 16 renomeou a convenção para proxy.ts, e a antiga
// ficou marcada como obsoleta.
export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;

  if (hasLocalePrefix(pathname)) {
    return NextResponse.next();
  }

  // Redirect e nao rewrite: dois URLs a servir a mesma pagina e o que faz o Google
  // escolher um deles sozinho, e depois discordar do canonico.
  const url = request.nextUrl.clone();
  url.pathname = `/${DEFAULT_LOCALE}${pathname === "/" ? "" : pathname}`;
  return NextResponse.redirect(url, 308);
}

export const config = {
  // /admin, /api, ficheiros do Next e os de SEO ficam fora do prefixo de lingua.
  // O ultimo grupo exclui qualquer caminho com extensao: sem ele, /retrato.jpg (que vive
  // em public/) era redirecionado para /pt/retrato.jpg, que nao existe — e era esse o
  // URL que o JSON-LD anunciava como imagem.
  matcher: ["/((?!admin|api|_next|favicon.ico|sitemap.xml|robots.txt|.*\\..*).*)"],
};

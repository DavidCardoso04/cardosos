import { NextResponse, type NextRequest } from "next/server";
import { DEFAULT_LOCALE, LOCALES } from "@/lib/i18n/routing";

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  if (LOCALES.some((l) => pathname === `/${l}` || pathname.startsWith(`/${l}/`))) {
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
  matcher: ["/((?!admin|api|_next|favicon.ico|sitemap.xml|robots.txt|opengraph-image).*)"],
};

import type { NextConfig } from "next";

/**
 * Cabecalhos de seguranca em todas as respostas. Ate 2026-09-03 nao havia nenhum, nem
 * aqui nem no Caddy: o /admin podia ser metido num iframe de outro site, e o browser
 * podia adivinhar tipos de conteudo. O HSTS fica no Caddy, que e quem termina o TLS —
 * aqui, em HTTP puro atras do proxy, nao faria sentido.
 *
 * Sem Content-Security-Policy para scripts: o Next injeta scripts inline na hidratacao
 * e uma CSP a serio exige nonces por pedido, que e trabalho que nao esta feito. O
 * frame-ancestors e o unico bocado de CSP que se aplica sem esse custo.
 */
const CABECALHOS_DE_SEGURANCA = [
  { key: "X-Content-Type-Options", value: "nosniff" },
  { key: "X-Frame-Options", value: "DENY" },
  { key: "Content-Security-Policy", value: "frame-ancestors 'none'" },
  { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
  { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=()" },
];

const nextConfig: NextConfig = {
  // Saída autónoma para a imagem de Docker: leva só o que o servidor precisa em vez do
  // node_modules inteiro — dezenas de MB por deploy em vez de centenas.
  output: "standalone",
  // "X-Powered-By: Next.js" so serve para dizer a quem ataca o que procurar.
  poweredByHeader: false,
  async headers() {
    return [{ source: "/(.*)", headers: CABECALHOS_DE_SEGURANCA }];
  },
};

export default nextConfig;

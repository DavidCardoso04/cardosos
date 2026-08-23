/**
 * Base pública do site. O domínio ainda não está registado — é o bloqueio mais antigo
 * do projeto — mas o valor tem de viver num sítio só para o dia em que estiver, e o
 * `metadataBase` do Next precisa dele para gerar URLs absolutos.
 */
export const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL ?? "https://cardosos.dev";

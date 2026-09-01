import { ImageResponse } from "next/og";
import { isLocale } from "@/lib/i18n/routing";
import { perfilParaSeo } from "@/lib/seo/metadata";

export const size = { width: 1200, height: 630 };
export const contentType = "image/png";
export const alt = "Imagem de partilha do site";

/**
 * Gerada e não um PNG no repositório: o texto muda com a língua, e um binário no git
 * fica desatualizado sem ninguém dar por isso.
 */
export default async function Image({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const en = isLocale(locale) && locale === "en";
  const perfil = await perfilParaSeo(locale);
  const nome = (perfil?.ownerName ?? "").toUpperCase();

  return new ImageResponse(
    (
      <div
        style={{
          height: "100%",
          width: "100%",
          display: "flex",
          flexDirection: "column",
          justifyContent: "center",
          padding: 80,
          background: "#f5f4f1",
          color: "#14161b",
        }}
      >
        <div style={{ fontSize: 88, fontWeight: 700, letterSpacing: -3 }}>{nome}</div>
        <div style={{ fontSize: 34, marginTop: 18, color: "#1a4fa3" }}>
          Application Support &amp; Development
        </div>
        <div style={{ fontSize: 26, marginTop: 40, color: "rgba(20,22,27,0.64)" }}>
          {en ? "this site reads itself: GitHub, database, no stale copy" : "este site lê-se a si próprio: GitHub, base de dados, nada escrito à mão"}
        </div>
      </div>
    ),
    size,
  );
}

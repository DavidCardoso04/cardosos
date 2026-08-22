import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Saída autónoma para a imagem de Docker: leva só o que o servidor precisa em vez do
  // node_modules inteiro — dezenas de MB por deploy em vez de centenas.
  output: "standalone",
};

export default nextConfig;

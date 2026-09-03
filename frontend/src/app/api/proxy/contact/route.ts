import { forwardToBackend } from "@/lib/api/proxy";

// Devolve o estado tal como veio, para o formulário poder distinguir 429 (limite) de
// 400 (validação) e de 502 (back-end em baixo).
export function POST(request: Request) {
  return forwardToBackend(request, "/contact");
}

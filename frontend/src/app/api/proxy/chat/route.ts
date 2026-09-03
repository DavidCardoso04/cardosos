import { forwardToBackend } from "@/lib/api/proxy";

// Devolve o estado tal como veio para o ChatDock poder distinguir 429 (limite) de 503
// (modelo em baixo) e mostrar a mensagem certa.
export function POST(request: Request) {
  return forwardToBackend(request, "/chat");
}

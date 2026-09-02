import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { beforeEach, afterEach, describe, expect, it, vi } from "vitest";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { ChatDock } from "./ChatDock";

/**
 * O chat dizia "assistente indisponivel" no servidor sem HTTPS, e nunca chegava a
 * falar com o back-end.
 *
 * A causa era o crypto.randomUUID a gerar a chave da sessao: essa funcao so existe em
 * contexto seguro — HTTPS ou localhost. Servido por HTTP simples num IP, e `undefined`,
 * e a chamada rebentava dentro do try, antes de o fetch sair. O catch mostrava a
 * mensagem de indisponivel, que apontava para o modelo quando o problema era o browser.
 *
 * Este teste apaga o randomUUID de proposito, para provar que ja nao e preciso.
 */
describe("ChatDock sem contexto seguro", () => {
  const randomUUIDOriginal = globalThis.crypto.randomUUID;

  beforeEach(() => {
    // Como num site em HTTP simples. Tapa-se em vez de se apagar: o randomUUID vive no
    // prototipo Crypto, portanto um `delete` sobre a instancia nao remove nada e o teste
    // passava com o defeito presente — foi o que aconteceu a primeira versao disto.
    Object.defineProperty(globalThis.crypto, "randomUUID", {
      value: undefined,
      configurable: true,
      writable: true,
    });
    sessionStorage.clear();
  });

  afterEach(() => {
    Object.defineProperty(globalThis.crypto, "randomUUID", {
      value: randomUUIDOriginal,
      configurable: true,
      writable: true,
    });
    vi.restoreAllMocks();
  });

  it("envia a pergunta e mostra a resposta", async () => {
    const fetchFalso = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({ reply: "O David trabalha com Java." }), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      }),
    );
    vi.stubGlobal("fetch", fetchFalso);

    render(
      <LocaleProvider locale="pt">
        <ChatDock />
      </LocaleProvider>,
    );
    fireEvent.click(screen.getByRole("button", { name: /perguntar/i }));
    fireEvent.change(screen.getByRole("textbox"), { target: { value: "Que linguagens?" } });
    fireEvent.click(screen.getByRole("button", { name: /enviar/i }));

    await waitFor(() => expect(fetchFalso).toHaveBeenCalledOnce());
    expect(await screen.findByText("O David trabalha com Java.")).toBeInTheDocument();
  });

  it("gera uma chave que o back-end aceita", async () => {
    const fetchFalso = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({ reply: "ok" }), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      }),
    );
    vi.stubGlobal("fetch", fetchFalso);

    render(
      <LocaleProvider locale="pt">
        <ChatDock />
      </LocaleProvider>,
    );
    fireEvent.click(screen.getByRole("button", { name: /perguntar/i }));
    fireEvent.change(screen.getByRole("textbox"), { target: { value: "ola" } });
    fireEvent.click(screen.getByRole("button", { name: /enviar/i }));

    await waitFor(() => expect(fetchFalso).toHaveBeenCalledOnce());
    const { sessionKey } = JSON.parse(fetchFalso.mock.calls[0][1].body as string);
    // O mesmo que o ChatRequest exige: @Size(min = 8, max = 64) e @Pattern([A-Za-z0-9-]+)
    expect(sessionKey).toMatch(/^[A-Za-z0-9-]{8,64}$/);
  });
});

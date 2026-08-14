"use client";

import { useEffect, useRef, useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type Message = { from: "me" | "ai"; text: string };
type ChatState = "idle" | "thinking" | "error";

const STATE_COLOR: Record<ChatState, string> = {
  idle: "bg-live",
  thinking: "bg-stale",
  error: "bg-fault",
};

export function ChatDock() {
  const { t } = useLocale();
  const [open, setOpen] = useState(false);
  const [state, setState] = useState<ChatState>("idle");
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const timer = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    return () => {
      if (timer.current) clearTimeout(timer.current);
    };
  }, []);

  const shown: Message[] = messages.length > 0 ? messages : [{ from: "ai", text: t.chat.seed }];

  function send() {
    const text = draft.trim();
    if (!text) return;
    setMessages([...shown, { from: "me", text }]);
    setDraft("");
    setState("thinking");
    if (timer.current) clearTimeout(timer.current);
    timer.current = setTimeout(() => {
      setState("error");
      setMessages((current) => [...current, { from: "ai", text: t.chat.fallback }]);
    }, 900);
  }

  return (
    <div className="fixed bottom-[clamp(14px,2vw,26px)] right-[clamp(14px,2vw,26px)] z-40 flex flex-col items-end gap-3">
      {open && (
        <div
          role="dialog"
          aria-label="Chat"
          className="w-[min(352px,calc(100vw-34px))] overflow-hidden rounded-2xl border border-hairline bg-surface shadow-[0_24px_60px_rgba(20,22,27,0.16)]"
        >
          <div className="flex items-center gap-2.5 border-b border-hairline px-4 py-[15px]">
            <span aria-hidden="true" className={`h-[7px] w-[7px] rounded-full ${STATE_COLOR[state]}`} />
            <span className="font-mono text-[10.5px] font-medium uppercase tracking-[0.09em] text-ink-soft">
              {t.chat.states[state]}
            </span>
            <span className="flex-1" />
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label={t.chat.close}
              className="cursor-pointer px-1 py-0.5 text-[15px] text-ink-faint"
            >
              ✕
            </button>
          </div>

          <div role="log" aria-live="polite" className="flex max-h-[300px] flex-col gap-3 overflow-y-auto p-4">
            {shown.map((message, index) => (
              <div
                key={index}
                className={`max-w-[86%] rounded-xl border px-3 py-2.5 font-body text-[13.5px] leading-[1.5] text-pretty ${
                  message.from === "me"
                    ? "self-end border-ink bg-ink text-paper"
                    : "self-start border-hairline bg-paper text-ink"
                }`}
              >
                {message.text}
              </div>
            ))}
          </div>

          <div className="flex gap-2 border-t border-hairline px-3.5 py-3">
            <input
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter") send();
              }}
              placeholder={t.chat.placeholder}
              className="flex-1 rounded-[9px] border border-hairline-strong px-3 py-2.5 font-body text-[13.5px] text-ink outline-none focus-visible:border-accent"
            />
            <button
              type="button"
              onClick={send}
              className="cursor-pointer rounded-[9px] bg-ink px-3.5 py-2.5 font-body text-[13px] font-medium text-paper"
            >
              {t.chat.send}
            </button>
          </div>

          <p className="m-0 px-4 pb-3.5 font-mono text-[10px] leading-[1.45] text-ink-faint">{t.chat.disclaimer}</p>
        </div>
      )}

      <button
        type="button"
        onClick={() => setOpen((current) => !current)}
        className="flex cursor-pointer items-center gap-2.5 rounded-pill bg-ink px-5 py-3.5 font-body text-[13.5px] font-medium text-paper shadow-[0_10px_30px_rgba(20,22,27,0.22)] hover:bg-accent"
      >
        <span aria-hidden="true" className="h-[7px] w-[7px] rounded-full bg-[#7aa6e6]" />
        {t.chat.fab}
      </button>
    </div>
  );
}

"use client";

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";

export function ThemeToggle() {
  const [theme, setTheme] = useState<"light" | "dark">("light");

  useEffect(() => {
    const current = document.documentElement.getAttribute("data-theme");
    setTheme(current === "dark" ? "dark" : "light");
  }, []);

  function toggle() {
    const next = theme === "dark" ? "light" : "dark";
    document.documentElement.setAttribute("data-theme", next);
    window.localStorage.setItem("cardosos-theme", next);
    setTheme(next);
  }

  return (
    <Button variant="ghost" size="sm" onClick={toggle} aria-label={theme === "dark" ? "Mudar para tema claro" : "Mudar para tema escuro"}>
      {theme === "dark" ? "☾" : "☀"}
    </Button>
  );
}

import Link from "next/link";
import { ThemeToggle } from "./ThemeToggle";

export function Header() {
  return (
    <header className="sticky top-0 z-40 flex h-16 items-center justify-between border-b border-hairline bg-panel/95 px-6 backdrop-blur">
      <Link href="/" className="font-display text-display-md text-ink">
        CardosOS
      </Link>
      <nav className="flex items-center gap-4">
        <Link href="/contacto" className="text-sm font-medium text-ink hover:text-azulejo">
          Contacto
        </Link>
        <ThemeToggle />
      </nav>
    </header>
  );
}

import { AdminPanel } from "@/components/admin/AdminPanel";
import { BackLink } from "@/components/layout/BackLink";

export const metadata = {
  // Painel, nao pagina publica: o titulo nao precisa do nome de ninguem.
  title: "Painel de administracao",
  // O painel não tem por que aparecer em motores de busca.
  robots: { index: false, follow: false },
};

export default function AdminPage() {
  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <BackLink className="mb-6" />
      <h1 className="mb-8 font-display text-section">
        <span className="text-ink-ghost">/</span>ADMIN
      </h1>
      <AdminPanel />
    </div>
  );
}

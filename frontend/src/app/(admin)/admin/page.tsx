import { AdminPanel } from "@/components/admin/AdminPanel";

export const metadata = {
  // Painel, nao pagina publica: o titulo nao precisa do nome de ninguem.
  title: "Painel de administracao",
  // O painel não tem por que aparecer em motores de busca.
  robots: { index: false, follow: false },
};

/** O cabecalho, a ligacao para o site e os separadores vivem no AdminPanel: dependem da sessao. */
export default function AdminPage() {
  return <AdminPanel />;
}

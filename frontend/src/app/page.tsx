import { Button } from "@/components/ui/button";

export default function HomePage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-4 p-8">
      <h1 className="text-4xl font-bold">CardosOS</h1>
      <p className="text-muted-foreground">Portfólio auto-alimentado — em construção.</p>
      <Button>Fala comigo</Button>
    </main>
  );
}

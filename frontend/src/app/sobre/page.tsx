import { getStack, isUnreachable } from "@/lib/api/client";
import { AboutDetail } from "@/components/about/AboutDetail";

export const metadata = { title: "Sobre — David Cardoso" };

export default async function AboutPage() {
  const result = await getStack();
  return <AboutDetail stack={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}

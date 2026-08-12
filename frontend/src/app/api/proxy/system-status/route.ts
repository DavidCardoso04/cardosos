import { getSystemStatus } from "@/lib/api/client";

export async function GET() {
  const status = await getSystemStatus();
  return Response.json(status ?? { sources: [] });
}

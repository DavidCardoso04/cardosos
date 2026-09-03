import { forwardToBackend } from "@/lib/api/proxy";

export function POST(request: Request) {
  return forwardToBackend(request, "/auth/login");
}

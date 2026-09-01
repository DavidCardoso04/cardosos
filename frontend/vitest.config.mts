import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";
import path from "node:path";

export default defineConfig({
  plugins: [react()],
  test: {
    environment: "jsdom",
    globals: true,
    setupFiles: ["./vitest.setup.ts"],
    include: ["src/**/*.test.{ts,tsx}"],
  },
  resolve: {
    // O mesmo atalho que o tsconfig usa: sem isto os componentes nao encontram "@/..."
    alias: { "@": path.resolve(__dirname, "src") },
  },
});

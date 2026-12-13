// Vite config. The proxy sends /api/* requests to Spring Boot on port 8080, so the browser sees one origin.
// Author: sandeeprsuthar
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

const proxy = { "/api": { target: "http://localhost:8080", changeOrigin: true } };

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy },
  preview: { port: 4173, proxy }
});

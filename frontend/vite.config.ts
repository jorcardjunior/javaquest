/// <reference types="vitest/config" />
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

const proxy = {
  '/api': {
    target: process.env.VITE_API_TARGET ?? 'http://localhost:8080',
    changeOrigin: true,
  },
}

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy,
    // Demo pública via tunnel cloudflared (DECISOES 2027-01-01): o Host
    // trycloudflare.com precisa ser aceito — o padrão (só localhost) devolve
    // 403. Nada além disso é exposto: o tunnel é ligado ao PC só quando
    // ligado.
    allowedHosts: ['.trycloudflare.com'],
  },
  preview: {
    proxy,
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: ['./src/test-setup.ts'],
    css: false,
  },
})

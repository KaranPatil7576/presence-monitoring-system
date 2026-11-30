
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  define: {
    global: 'globalThis',
  },
  test: {
    environment: 'jsdom',
  },
  preview: {
    allowedHosts: [
      'spirited-illumination-production-4aa70f2c.up.railway.app',
    ],
  },
});

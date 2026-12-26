import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// During local `npm run dev`, the browser hits Vite (default :5173) and any
// request starting with /api is proxied to the running api-gateway on the host
// (:18080). In production the same /api path is served by nginx, which proxies
// to the api-gateway container -- so the app code never needs to know the
// gateway's real address.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:18080',
        changeOrigin: true,
      },
    },
  },
});

import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  base: '/app/',
  server: {
    port: 3000,
    proxy: {
      '/api/books': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/api/orders': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        configure: (proxy) => {
          proxy.on('proxyRes', (proxyRes, req, res) => {
            if ([301, 302, 303, 307, 308].includes(proxyRes.statusCode)) {
              const location = proxyRes.headers['location'];
              if (location) {
                // intercept redirect and return as JSON to fix CORS issue in SPA
                res.statusCode = 200;
                res.setHeader('Content-Type', 'application/json');
                res.end(JSON.stringify({ payment_url: location }));
              }
            }
          });
        }
      }
    }
  }
});

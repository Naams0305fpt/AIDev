/// <reference types="vitest" />
// (THÊM DÒNG NÀY Ở TRÊN CÙNG)

import { defineConfig } from 'vite'; // <-- SỬA LẠI DÒNG NÀY
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:9090',
        changeOrigin: true,
        secure: false,
        // Dòng rewrite này không cần thiết, bạn có thể xóa nó
        // rewrite: (path) => path, 
      },
    },
  },
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
    css: true,
  },
});
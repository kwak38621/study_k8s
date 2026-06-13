import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Vite 설정: React 플러그인 + 개발 서버 포트 5173
//  proxy: 개발 중 /api 로 가는 요청을 백엔드(8080)로 전달 → 상대경로 + CORS 없이 개발 가능
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/uploads': 'http://localhost:8080',
    },
  },
})

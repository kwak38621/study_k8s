import axios from 'axios'

// 백엔드 API 클라이언트 (axios 인스턴스)
//  baseURL를 비워 상대경로(/api/...)로 호출 → 같은 출처(origin)로 나감 → CORS 불필요
//  실제 백엔드 연결은 각 환경의 프록시가 담당:
//   - 개발: Vite dev 프록시 (/api → localhost:8080)
//   - compose/k8s: nginx / Ingress 가 /api 를 backend 로 전달
const client = axios.create({
  baseURL: '',
})

// 요청 인터셉터: 매 요청마다 localStorage의 JWT를 Authorization 헤더에 자동 첨부
//  → 매번 직접 헤더 넣을 필요 없음 (jwt-guide.html의 "Bearer 토큰" 자동화)
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default client

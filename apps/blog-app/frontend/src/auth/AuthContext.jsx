import { createContext, useContext, useEffect, useState } from 'react'
import client from '../api/client'

// 로그인 상태 + 현재 사용자 정보를 앱 전체에서 공유하는 Context
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('token'))
  const [currentUser, setCurrentUser] = useState(null)   // 내 정보 (id, email, nickname)

  // 토큰이 있으면 "내 정보(/me)"를 불러와 currentUser에 저장
  //  → 프론트가 "지금 로그인한 내가 누구인지" 알게 됨 (권한 UI 제어용)
  useEffect(() => {
    if (token) {
      client.get('/api/auth/me')
        .then((res) => setCurrentUser(res.data))
        .catch(() => { // 토큰 만료/무효 → 정리
          localStorage.removeItem('token')
          setToken(null)
          setCurrentUser(null)
        })
    } else {
      setCurrentUser(null)
    }
  }, [token])

  const login = async (email, password) => {
    const res = await client.post('/api/auth/login', { email, password })
    localStorage.setItem('token', res.data.accessToken)
    setToken(res.data.accessToken)   // → useEffect가 /me 자동 호출
  }

  const logout = () => {
    localStorage.removeItem('token')
    setToken(null)
  }

  // 내 정보 다시 불러오기 (닉네임 변경 후 화면 갱신용)
  const refreshUser = async () => {
    const res = await client.get('/api/auth/me')
    setCurrentUser(res.data)
  }

  const value = { token, currentUser, isLoggedIn: !!token, login, logout, refreshUser }
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}

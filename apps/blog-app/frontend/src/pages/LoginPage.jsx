import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

// 로그인 페이지
export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  // 폼 제출 → 로그인 시도
  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await login(email, password)
      navigate('/')   // 성공 → 홈으로
    } catch (err) {
      setError(err.response?.data?.message || '로그인 실패')
    }
  }

  return (
    <div className="auth-wrap">
      <h2>로그인</h2>
      <form onSubmit={onSubmit} className="card">
        <label>이메일</label>
        <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="test@blog.com" />
        <label>비밀번호</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        {error && <div className="error">{error}</div>}
        <button className="btn" type="submit" style={{ width: '100%', justifyContent: 'center' }}>로그인</button>
      </form>
    </div>
  )
}

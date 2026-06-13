import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import client from '../api/client'
import { useAuth } from '../auth/AuthContext'

// 프로필 설정 페이지 (닉네임 변경 + 비밀번호 변경)
export default function ProfilePage() {
  const { currentUser, isLoggedIn, refreshUser } = useAuth()
  const navigate = useNavigate()

  const [nickname, setNickname] = useState('')
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '' })
  const [msg, setMsg] = useState('')
  const [err, setErr] = useState('')

  // 미로그인 차단 + 현재 닉네임 채우기
  useEffect(() => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (currentUser) setNickname(currentUser.nickname)
  }, [isLoggedIn, currentUser])

  // 닉네임 저장
  const saveNickname = async (e) => {
    e.preventDefault()
    setMsg(''); setErr('')
    try {
      await client.patch('/api/auth/me', { nickname })
      await refreshUser()   // 상단 등 화면 갱신
      setMsg('닉네임을 변경했어요.')
    } catch (e2) {
      setErr(e2.response?.data?.message || '변경 실패')
    }
  }

  // 비밀번호 변경
  const savePassword = async (e) => {
    e.preventDefault()
    setMsg(''); setErr('')
    try {
      await client.put('/api/auth/me/password', pw)
      setPw({ currentPassword: '', newPassword: '' })
      setMsg('비밀번호를 변경했어요.')
    } catch (e2) {
      setErr(e2.response?.data?.message || '변경 실패')
    }
  }

  if (!currentUser) return <div className="muted">불러오는 중...</div>

  return (
    <div className="auth-wrap">
      <h2>프로필 설정</h2>

      {msg && <div className="error" style={{ color: 'var(--accent)', background: 'var(--accent-weak)' }}>{msg}</div>}
      {err && <div className="error">{err}</div>}

      <form onSubmit={saveNickname} className="card">
        <label>이메일 (변경 불가)</label>
        <input value={currentUser.email} disabled />
        <label>닉네임</label>
        <input value={nickname} onChange={(e) => setNickname(e.target.value)} />
        <button className="btn" type="submit" style={{ width: '100%', justifyContent: 'center' }}>닉네임 저장</button>
      </form>

      <form onSubmit={savePassword} className="card">
        <h3 style={{ marginTop: 0 }}>비밀번호 변경</h3>
        <label>현재 비밀번호</label>
        <input type="password" value={pw.currentPassword}
          onChange={(e) => setPw({ ...pw, currentPassword: e.target.value })} />
        <label>새 비밀번호 (8자 이상)</label>
        <input type="password" value={pw.newPassword}
          onChange={(e) => setPw({ ...pw, newPassword: e.target.value })} />
        <button className="btn" type="submit" style={{ width: '100%', justifyContent: 'center' }}>비밀번호 변경</button>
      </form>
    </div>
  )
}

import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import client from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { useTheme } from '../theme/useTheme'
import CategorySidebar from './CategorySidebar'

// 공통 레이아웃: 상단 네비 + 왼쪽 사이드바 + 메인(children)
export default function Layout({ children }) {
  const { isLoggedIn, logout, currentUser } = useAuth()
  const { theme, toggle } = useTheme()
  const navigate = useNavigate()
  const [unread, setUnread] = useState(0)

  // 로그인 상태면 안 읽은 알림 수를 주기적으로(20초) 가져옴 → 벨 뱃지
  useEffect(() => {
    if (!isLoggedIn) { setUnread(0); return }
    const fetchUnread = () =>
      client.get('/api/notifications/unread-count').then((r) => setUnread(r.data.count)).catch(() => {})
    fetchUnread()
    const timer = setInterval(fetchUnread, 20000)
    return () => clearInterval(timer)
  }, [isLoggedIn])

  return (
    <div className="app">
      <nav className="nav">
        <Link to="/" className="brand">◆ devlog</Link>
        <span className="spacer" />
        {isLoggedIn ? (
          <>
            <Link to="/mine" className="nav-link">내 글</Link>
            <Link to="/bookmarks" className="nav-link">북마크</Link>
            <Link to="/notifications" className="nav-link bell">
              🔔{unread > 0 && <span className="badge">{unread}</span>}
            </Link>
            <Link to="/profile" className="nav-link">{currentUser?.nickname || '프로필'}</Link>
            <Link to="/posts/new" className="btn">글쓰기</Link>
            <button className="btn secondary" onClick={() => { logout(); navigate('/') }}>로그아웃</button>
          </>
        ) : (
          <>
            <Link to="/login" className="nav-link">로그인</Link>
            <Link to="/signup" className="nav-link">회원가입</Link>
          </>
        )}
        {/* 라이트/다크 토글 */}
        <button className="toggle-btn" onClick={toggle} title="테마 전환">
          {theme === 'light' ? '🌙' : '☀️'}
        </button>
      </nav>

      <div className="body-wrap">
        <CategorySidebar />
        <main className="main">{children}</main>
      </div>
    </div>
  )
}

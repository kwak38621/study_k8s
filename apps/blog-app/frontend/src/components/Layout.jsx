import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { useTheme } from '../theme/useTheme'
import CategorySidebar from './CategorySidebar'

// 공통 레이아웃: 상단 네비 + 왼쪽 사이드바 + 메인(children)
export default function Layout({ children }) {
  const { isLoggedIn, logout } = useAuth()
  const { theme, toggle } = useTheme()
  const navigate = useNavigate()

  return (
    <div className="app">
      <nav className="nav">
        <Link to="/" className="brand">◆ devlog</Link>
        <span className="spacer" />
        {isLoggedIn ? (
          <>
            <Link to="/mine" className="nav-link">내 글</Link>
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

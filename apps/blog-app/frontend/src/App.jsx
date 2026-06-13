import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import PostListPage from './pages/PostListPage'
import PostDetailPage from './pages/PostDetailPage'
import PostFormPage from './pages/PostFormPage'
import MyPostsPage from './pages/MyPostsPage'
import ProfilePage from './pages/ProfilePage'
import BookmarksPage from './pages/BookmarksPage'
import NotificationsPage from './pages/NotificationsPage'
import LoginPage from './pages/LoginPage'
import SignupPage from './pages/SignupPage'

// 라우팅 — 모든 페이지를 공통 Layout(네비+사이드바)으로 감쌈
export default function App() {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<PostListPage />} />
        <Route path="/mine" element={<MyPostsPage />} />
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/bookmarks" element={<BookmarksPage />} />
        <Route path="/notifications" element={<NotificationsPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/signup" element={<SignupPage />} />
        <Route path="/posts/new" element={<PostFormPage />} />
        <Route path="/posts/:id" element={<PostDetailPage />} />
        <Route path="/posts/:id/edit" element={<PostFormPage />} />
      </Routes>
    </Layout>
  )
}

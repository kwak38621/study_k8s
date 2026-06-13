import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import client from '../api/client'

// 내가 저장한 글 목록 (인증 필요 — /api/bookmarks)
export default function BookmarksPage() {
  const navigate = useNavigate()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)

  useEffect(() => {
    client.get('/api/bookmarks', { params: { page, size: 5 } })
      .then((res) => setData(res.data))
      .catch(() => navigate('/login'))   // 미인증이면 로그인으로
  }, [page])

  if (!data) return <div className="muted">불러오는 중...</div>

  return (
    <div>
      <h2 className="page-title">🔖 북마크</h2>
      {data.content.length === 0 && <p className="muted">저장한 글이 없어요.</p>}
      {data.content.map((post) => (
        <div className="card post-item" key={post.id} onClick={() => navigate(`/posts/${post.id}`)}>
          {post.thumbnailUrl && <img className="post-thumb" src={post.thumbnailUrl} alt="" />}
          <span className="cat-badge">{post.categoryName}</span>
          <h3><Link to={`/posts/${post.id}`}>{post.title}</Link></h3>
          <div className="post-meta muted">
            <span>✍️ {post.authorNickname || '익명'}</span>
            <span>· 👁 {post.viewCount}</span>
            <span>❤️ {post.likeCount}</span>
            <span>💬 {post.commentCount}</span>
          </div>
        </div>
      ))}
      {data.totalPages > 1 && (
        <div className="pagination">
          <button className="btn secondary" disabled={data.first} onClick={() => setPage(page - 1)}>← 이전</button>
          <span className="muted">{data.page + 1} / {data.totalPages}</span>
          <button className="btn secondary" disabled={data.last} onClick={() => setPage(page + 1)}>다음 →</button>
        </div>
      )}
    </div>
  )
}

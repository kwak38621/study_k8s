import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import client from '../api/client'

// 내가 쓴 글 목록 (인증 필요 — /api/posts/mine)
export default function MyPostsPage() {
  const navigate = useNavigate()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)

  useEffect(() => {
    client.get('/api/posts/mine', { params: { page, size: 5 } })
      .then((res) => setData(res.data))
      .catch(() => navigate('/login'))   // 미인증이면 로그인으로
  }, [page])

  if (!data) return <div className="muted">불러오는 중...</div>

  return (
    <div>
      <h2 className="page-title">📝 내가 쓴 글</h2>
      {data.content.length === 0 && <p className="muted">아직 쓴 글이 없어요.</p>}
      {data.content.map((post) => (
        <div className="card post-item" key={post.id} onClick={() => navigate(`/posts/${post.id}`)}>
          <span className="cat-badge">{post.categoryName}</span>
          <h3><Link to={`/posts/${post.id}`}>{post.title}</Link></h3>
          <div className="post-meta muted">
            <span>{post.createdAt?.slice(0, 10)}</span>
            <span>·</span>
            <span>👁 {post.viewCount}</span>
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

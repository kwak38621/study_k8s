import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import client from '../api/client'

// 알림 종류 → 표시 문구
function message(n) {
  const who = n.actorNickname || '누군가'
  if (n.type === 'COMMENT') return `${who}님이 회원님의 글에 댓글을 남겼어요.`
  if (n.type === 'LIKE') return `${who}님이 회원님의 글을 좋아해요.`
  return '새 알림'
}

// 알림 목록 페이지 (진입 시 모두 읽음 처리)
export default function NotificationsPage() {
  const navigate = useNavigate()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)

  useEffect(() => {
    client.get('/api/notifications', { params: { page, size: 10 } })
      .then((res) => {
        setData(res.data)
        // 목록을 봤으니 전부 읽음 처리 (뱃지 비우기)
        client.post('/api/notifications/read').catch(() => {})
      })
      .catch(() => navigate('/login'))
  }, [page])

  if (!data) return <div className="muted">불러오는 중...</div>

  return (
    <div>
      <h2 className="page-title">🔔 알림</h2>
      {data.content.length === 0 && <p className="muted">알림이 없어요.</p>}
      {data.content.map((n) => (
        <div className={`card noti ${n.read ? '' : 'unread'}`} key={n.id}
          onClick={() => navigate(`/posts/${n.postId}`)} style={{ cursor: 'pointer' }}>
          <div>{message(n)}</div>
          <div className="muted" style={{ fontSize: 12, marginTop: 4 }}>
            {n.createdAt?.slice(0, 16).replace('T', ' ')}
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

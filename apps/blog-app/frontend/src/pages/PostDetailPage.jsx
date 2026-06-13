import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import client from '../api/client'
import { useAuth } from '../auth/AuthContext'

// 글 상세 페이지 (댓글 + 좋아요 포함)
export default function PostDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isLoggedIn, currentUser } = useAuth()

  const [post, setPost] = useState(null)
  const [comments, setComments] = useState([])
  const [likeCount, setLikeCount] = useState(0)
  const [bookmarked, setBookmarked] = useState(false)
  const [newComment, setNewComment] = useState('')
  const [replyTo, setReplyTo] = useState(null)   // 답글 입력창이 열린 댓글 id
  const [replyText, setReplyText] = useState('')

  // 글 + 댓글 불러오기 (좋아요 수는 글 데이터에 포함됨 — 비정규화 덕분에 별도 호출 불필요)
  const load = () => {
    client.get(`/api/posts/${id}`).then((res) => { setPost(res.data); setLikeCount(res.data.likeCount) })
    client.get(`/api/posts/${id}/comments`).then((res) => setComments(res.data))
    // 로그인했으면 내 북마크 상태도 조회
    if (isLoggedIn) {
      client.get(`/api/bookmarks/${id}/status`).then((res) => setBookmarked(res.data.bookmarked)).catch(() => {})
    }
  }
  useEffect(load, [id])

  // 북마크 토글
  const toggleBookmark = async () => {
    if (!isLoggedIn) return alert('로그인이 필요해요.')
    const res = await client.post(`/api/bookmarks/${id}`)
    setBookmarked(res.data.bookmarked)
  }

  // 좋아요 토글 (로그인 필요) → 응답의 likeCount 반영
  const toggleLike = async () => {
    if (!isLoggedIn) return alert('로그인이 필요해요.')
    const res = await client.post(`/api/posts/${id}/like`)
    setLikeCount(res.data.likeCount)
  }

  // 댓글 작성
  const submitComment = async (e) => {
    e.preventDefault()
    if (!newComment.trim()) return
    await client.post(`/api/posts/${id}/comments`, { content: newComment })
    setNewComment('')
    load()
  }

  // 답글 작성 (parentId 포함)
  const submitReply = async (parentId) => {
    if (!replyText.trim()) return
    await client.post(`/api/posts/${id}/comments`, { content: replyText, parentId })
    setReplyText('')
    setReplyTo(null)
    load()
  }

  // 글 삭제 (본인만 → 아니면 백엔드가 403)
  const deletePost = async () => {
    if (!confirm('정말 삭제할까요?')) return
    try {
      await client.delete(`/api/posts/${id}`)
      navigate('/')
    } catch (err) {
      alert(err.response?.data?.message || '삭제 실패')
    }
  }

  // 댓글 삭제
  const deleteComment = async (commentId) => {
    try {
      await client.delete(`/api/comments/${commentId}`)
      load()
    } catch (err) {
      alert(err.response?.data?.message || '삭제 실패')
    }
  }

  if (!post) return <div className="container">불러오는 중...</div>

  // 내 글인지: 현재 로그인 사용자 id === 글 작성자 id
  const isMine = currentUser && currentUser.id === post.authorId

  return (
    <div>
      <div className="card">
        <span className="cat-badge">{post.categoryName}</span>
        <h2 style={{ margin: '8px 0' }}>{post.title}</h2>
        <div className="muted">✍️ {post.authorNickname || '익명'} · {post.createdAt?.slice(0, 10)} · 👁 {post.viewCount} · 💬 {post.commentCount}</div>
        {post.thumbnailUrl && <img src={post.thumbnailUrl} alt="" style={{ maxWidth: '100%', borderRadius: 12, marginTop: 14 }} />}
        <div style={{ margin: '16px 0', whiteSpace: 'pre-wrap' }}>{post.content}</div>
        <div>{post.tagNames?.map((t) => (
          // 태그 클릭 → 목록에서 그 태그로 필터
          <span className="tag clickable" key={t} onClick={() => navigate(`/?tag=${encodeURIComponent(t)}`)}>#{t}</span>
        ))}</div>
        <div style={{ marginTop: 16, display: 'flex', gap: 8 }}>
          <button className="btn like-btn" onClick={toggleLike}>❤️ {likeCount}</button>
          <button className="btn secondary" onClick={toggleBookmark}>{bookmarked ? '🔖 저장됨' : '🔖 저장'}</button>
          {/* 내 글일 때만 수정/삭제 노출 (실제 차단은 백엔드 403이 담당) */}
          {isMine && (
            <>
              <Link to={`/posts/${id}/edit`} className="btn secondary">수정</Link>
              <button className="btn danger" onClick={deletePost}>삭제</button>
            </>
          )}
        </div>
      </div>

      <div className="card">
        <h3>댓글 ({post.commentCount})</h3>
        {comments.map((c) => (
          <div className="comment" key={c.id}>
            <b>{c.authorNickname}</b> <span className="muted">{c.createdAt?.slice(0, 16).replace('T', ' ')}</span>
            <div>{c.content}</div>
            <div style={{ marginTop: 4, display: 'flex', gap: 8 }}>
              {isLoggedIn && (
                <button className="link-btn" onClick={() => { setReplyTo(replyTo === c.id ? null : c.id); setReplyText('') }}>
                  답글
                </button>
              )}
              {currentUser && currentUser.id === c.authorId && (
                <button className="link-btn danger-text" onClick={() => deleteComment(c.id)}>삭제</button>
              )}
            </div>

            {/* 답글 입력창 */}
            {replyTo === c.id && (
              <div style={{ marginTop: 8 }}>
                <textarea value={replyText} onChange={(e) => setReplyText(e.target.value)}
                  placeholder="답글을 입력하세요" style={{ minHeight: 50 }} />
                <button className="btn" onClick={() => submitReply(c.id)}>답글 등록</button>
              </div>
            )}

            {/* 답글 목록 (들여쓰기) */}
            {c.replies?.map((r) => (
              <div className="comment reply" key={r.id}>
                <b>{r.authorNickname}</b> <span className="muted">{r.createdAt?.slice(0, 16).replace('T', ' ')}</span>
                <div>{r.content}</div>
                {currentUser && currentUser.id === r.authorId && (
                  <button className="link-btn danger-text" onClick={() => deleteComment(r.id)}>삭제</button>
                )}
              </div>
            ))}
          </div>
        ))}
        {isLoggedIn ? (
          <form onSubmit={submitComment} style={{ marginTop: 12 }}>
            <textarea value={newComment} onChange={(e) => setNewComment(e.target.value)} placeholder="댓글을 입력하세요" style={{ minHeight: 60 }} />
            <button className="btn" type="submit">댓글 등록</button>
          </form>
        ) : (
          <p className="muted">댓글을 쓰려면 로그인하세요.</p>
        )}
      </div>
    </div>
  )
}

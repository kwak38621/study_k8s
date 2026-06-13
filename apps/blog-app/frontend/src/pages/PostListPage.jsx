import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import client from '../api/client'

// 글 목록 페이지 (검색 + 정렬 + 페이지네이션)
//  카테고리/태그 필터는 사이드바에서 URL 쿼리(?categoryId=, ?tag=)로 전달됨
export default function PostListPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const categoryId = searchParams.get('categoryId') || ''
  const tag = searchParams.get('tag') || ''

  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [q, setQ] = useState('')
  const [appliedQ, setAppliedQ] = useState('')
  const [sort, setSort] = useState('latest')

  useEffect(() => {
    if (appliedQ) {
      // 검색어 있으면 Full-Text 검색 엔드포인트 (관련도순, 카테고리/태그/정렬 미적용)
      client.get('/api/posts/search', { params: { q: appliedQ, page, size: 5 } })
        .then((res) => setData(res.data))
    } else {
      // 평소엔 목록 (카테고리/태그 필터 + 정렬)
      const params = { page, size: 5, sort }
      if (categoryId) params.categoryId = categoryId
      if (tag) params.tag = tag
      client.get('/api/posts', { params }).then((res) => setData(res.data))
    }
  }, [page, appliedQ, categoryId, sort, tag])

  // 필터/정렬 바뀌면 0페이지로
  useEffect(() => { setPage(0) }, [appliedQ, categoryId, sort, tag])

  const onSearch = (e) => { e.preventDefault(); setAppliedQ(q) }

  if (!data) return <div className="muted">불러오는 중...</div>

  return (
    <div>
      <h2 className="page-title">📚 글 목록</h2>

      <div className="toolbar">
        <form onSubmit={onSearch} className="search-form">
          <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="🔍 제목·내용 검색" />
          <button className="btn" type="submit">검색</button>
        </form>
        <select value={sort} onChange={(e) => setSort(e.target.value)}>
          <option value="latest">최신순</option>
          <option value="views">조회수순</option>
          <option value="likes">인기순</option>
        </select>
      </div>

      {/* 태그 필터 활성 표시 */}
      {tag && (
        <div className="filter-chip">
          태그 필터: <b>#{tag}</b>
          <button onClick={() => setSearchParams({})}>✕</button>
        </div>
      )}

      {data.content.length === 0 && <p className="muted">결과가 없어요.</p>}
      {data.content.map((post) => (
        <div className="card post-item" key={post.id} onClick={() => navigate(`/posts/${post.id}`)}>
          {post.thumbnailUrl && <img className="post-thumb" src={post.thumbnailUrl} alt="" />}
          <span className="cat-badge">{post.categoryName}</span>
          <h3><Link to={`/posts/${post.id}`}>{post.title}</Link></h3>
          <div className="post-meta muted">
            <span>✍️ {post.authorNickname || '익명'}</span>
            <span>· {post.createdAt?.slice(0, 10)}</span>
            <span>· 👁 {post.viewCount}</span>
            <span>❤️ {post.likeCount}</span>
            <span>💬 {post.commentCount}</span>
          </div>
          <div style={{ marginTop: 8 }}>
            {post.tagNames?.map((t) => (
              <span className="tag clickable" key={t}
                onClick={(e) => { e.stopPropagation(); setSearchParams({ tag: t }) }}>#{t}</span>
            ))}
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

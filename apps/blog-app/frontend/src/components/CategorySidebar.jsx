import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import client from '../api/client'

// 왼쪽 카테고리 사이드바 (+ 태그 위젯)
//  카테고리 클릭 → 홈에서 ?categoryId= 로 필터 / 태그 클릭 → ?tag=
export default function CategorySidebar() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const activeCat = searchParams.get('categoryId') || ''   // 현재 선택된 카테고리

  const [categories, setCategories] = useState([])
  const [tags, setTags] = useState([])
  const [totalCount, setTotalCount] = useState(0)

  useEffect(() => {
    client.get('/api/categories').then((res) => {
      setCategories(res.data)
      // "전체 글" 개수 = 카테고리별 개수 합
      setTotalCount(res.data.reduce((sum, c) => sum + c.postCount, 0))
    })
    client.get('/api/tags').then((res) => setTags(res.data))
  }, [])

  return (
    <aside className="sidebar">
      <div className="side-label">카테고리</div>
      <div className={`side-cat ${activeCat === '' ? 'on' : ''}`} onClick={() => navigate('/')}>
        <span>전체 글</span><span className="cnt">{totalCount}</span>
      </div>
      {categories.map((c) => (
        <div key={c.id}
          className={`side-cat ${String(c.id) === activeCat ? 'on' : ''}`}
          onClick={() => navigate(`/?categoryId=${c.id}`)}>
          <span>{c.name}</span><span className="cnt">{c.postCount}</span>
        </div>
      ))}

      {tags.length > 0 && (
        <>
          <div className="side-label" style={{ marginTop: 18 }}>태그</div>
          <div className="side-tags">
            {/* 사이드바가 길어지지 않게 최대 8개만 노출 */}
            {tags.slice(0, 8).map((t) => (
              <span className="tag clickable" key={t.id}
                onClick={() => navigate(`/?tag=${encodeURIComponent(t.name)}`)}>#{t.name}</span>
            ))}
          </div>
        </>
      )}
    </aside>
  )
}

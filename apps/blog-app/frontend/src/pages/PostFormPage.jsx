import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import client from '../api/client'

// 글 작성 / 수정 페이지 (URL에 id가 있으면 수정 모드)
export default function PostFormPage() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const [categories, setCategories] = useState([])
  const [form, setForm] = useState({ title: '', content: '', categoryId: '', tagNames: '', thumbnailUrl: '' })
  const [error, setError] = useState('')
  const [uploading, setUploading] = useState(false)

  // 카테고리 목록 + (수정이면) 기존 글 불러오기
  useEffect(() => {
    client.get('/api/categories').then((res) => setCategories(res.data))
    if (isEdit) {
      client.get(`/api/posts/${id}`).then((res) => {
        const p = res.data
        setForm({
          title: p.title,
          content: p.content,
          categoryId: '',   // 카테고리 id는 응답에 이름만 있어 비워둠 (다시 선택)
          tagNames: (p.tagNames || []).join(', '),
          thumbnailUrl: p.thumbnailUrl || '',
        })
      })
    }
  }, [id])

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  // 이미지 파일 선택 → 업로드 → 반환된 url을 thumbnailUrl에 저장
  const onUpload = async (e) => {
    const file = e.target.files?.[0]
    if (!file) return
    setUploading(true)
    setError('')
    try {
      const fd = new FormData()
      fd.append('file', file)
      const res = await client.post('/api/uploads', fd)
      setForm((f) => ({ ...f, thumbnailUrl: res.data.url }))
    } catch (err) {
      setError(err.response?.data?.message || '이미지 업로드 실패 (로그인 확인)')
    } finally {
      setUploading(false)
    }
  }

  // 저장: 생성(POST) 또는 수정(PUT)
  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    // "tag1, tag2" 문자열 → 배열로 변환
    const body = {
      title: form.title,
      content: form.content,
      categoryId: Number(form.categoryId),
      tagNames: form.tagNames.split(',').map((t) => t.trim()).filter(Boolean),
      thumbnailUrl: form.thumbnailUrl || null,
    }
    try {
      if (isEdit) {
        await client.put(`/api/posts/${id}`, body)
        navigate(`/posts/${id}`)
      } else {
        const res = await client.post('/api/posts', body)
        navigate(`/posts/${res.data.id}`)
      }
    } catch (err) {
      setError(err.response?.data?.message || '저장 실패 (로그인했는지 확인)')
    }
  }

  return (
    <div>
      <h2 className="page-title">{isEdit ? '글 수정' : '글 작성'}</h2>
      <form onSubmit={onSubmit} className="card">
        <label>제목</label>
        <input name="title" value={form.title} onChange={onChange} />
        <label>카테고리</label>
        <select name="categoryId" value={form.categoryId} onChange={onChange}>
          <option value="">선택하세요</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <label>썸네일 이미지 (선택)</label>
        <input type="file" accept="image/*" onChange={onUpload} />
        {uploading && <p className="muted">업로드 중...</p>}
        {form.thumbnailUrl && (
          <div style={{ marginBottom: 14 }}>
            <img src={form.thumbnailUrl} alt="썸네일" style={{ maxWidth: 200, borderRadius: 10, display: 'block' }} />
            <button type="button" className="link-btn danger-text" style={{ marginTop: 4 }}
              onClick={() => setForm((f) => ({ ...f, thumbnailUrl: '' }))}>이미지 제거</button>
          </div>
        )}
        <label>내용</label>
        <textarea name="content" value={form.content} onChange={onChange} />
        <label>태그 (쉼표로 구분: 예) Java, Spring)</label>
        <input name="tagNames" value={form.tagNames} onChange={onChange} />
        {error && <div className="error">{error}</div>}
        <button className="btn" type="submit">{isEdit ? '수정 완료' : '작성 완료'}</button>
      </form>
    </div>
  )
}

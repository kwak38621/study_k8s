import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import client from '../api/client'

// 회원가입 페이지
export default function SignupPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '', nickname: '' })
  const [error, setError] = useState('')

  // 입력값 변경 핸들러 (필드명으로 구분)
  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await client.post('/api/auth/signup', form)
      alert('가입 완료! 로그인해주세요.')
      navigate('/login')
    } catch (err) {
      setError(err.response?.data?.message || '가입 실패')
    }
  }

  return (
    <div className="auth-wrap">
      <h2>회원가입</h2>
      <form onSubmit={onSubmit} className="card">
        <label>이메일</label>
        <input name="email" value={form.email} onChange={onChange} />
        <label>비밀번호 (8자 이상)</label>
        <input name="password" type="password" value={form.password} onChange={onChange} />
        <label>닉네임</label>
        <input name="nickname" value={form.nickname} onChange={onChange} />
        {error && <div className="error">{error}</div>}
        <button className="btn" type="submit" style={{ width: '100%', justifyContent: 'center' }}>가입하기</button>
      </form>
    </div>
  )
}

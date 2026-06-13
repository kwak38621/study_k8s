import { useEffect, useState } from 'react'

// 라이트/다크 테마 훅
//  - 초기값: localStorage > 없으면 시스템 설정(prefers-color-scheme)
//  - 변경 시 <html data-theme="..."> 갱신 + localStorage 저장 (새로고침해도 유지)
export function useTheme() {
  const [theme, setTheme] = useState(() => {
    const saved = localStorage.getItem('theme')
    if (saved) return saved
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
  })

  // theme 바뀔 때마다 html 속성 + 저장 동기화
  useEffect(() => {
    document.documentElement.dataset.theme = theme
    localStorage.setItem('theme', theme)
  }, [theme])

  const toggle = () => setTheme((t) => (t === 'light' ? 'dark' : 'light'))
  return { theme, toggle }
}

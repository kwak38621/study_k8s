# blog-app 프론트엔드 리디자인 설계

작성일: 2026-06-11
대상: `apps/blog-app/frontend` (React + Vite)

## 1. 목표

기존 다크 GitHub풍의 평범한 UI를 **모던 SaaS 스타일(Notion/Linear 느낌)** 로 개편해, 사람들이 실제로 쓰고 싶은 가독성 높은 블로그로 만든다.

확정된 방향:
- **레이아웃**: 상단 네비 + **왼쪽 카테고리 사이드바** + 메인 콘텐츠
- **스타일**: 연회색 배경, 둥근 카드, 은은한 그림자
- **포인트색**: 인디고 (light `#4f46e5` / dark `#818cf8`)
- **라이트/다크 모드 토글** (CSS 변수 + `data-theme` + localStorage, 시스템 설정 기본 반영)

비목표(YAGNI): 새 UI 라이브러리 도입 X, 기능 추가 X(순수 디자인/레이아웃 개편), 백엔드 대규모 변경 X.

## 2. 테마 시스템

**방식**: CSS 커스텀 프로퍼티 + `document.documentElement[data-theme]`.

`src/styles.css`(또는 `theme.css`)에 토큰 정의:

```
:root {                      /* light (기본) */
  --bg:#f5f6f8; --surface:#ffffff; --text:#1a1a2e; --muted:#8a93a6;
  --border:#eceef2; --accent:#4f46e5; --accent-weak:#eef2ff;
  --shadow:0 2px 8px rgba(20,20,50,.06); --radius:14px;
}
:root[data-theme="dark"] {
  --bg:#121317; --surface:#1b1d24; --text:#eceef2; --muted:#8a93a6;
  --border:#2a2d36; --accent:#818cf8; --accent-weak:#23263a;
  --shadow:0 2px 10px rgba(0,0,0,.4);
}
```

모든 컴포넌트는 하드코딩 색 대신 `var(--*)` 사용.

**토글 로직** (`ThemeContext` 또는 작은 훅 `useTheme`):
- 초기값: `localStorage.theme` → 없으면 `matchMedia('(prefers-color-scheme: dark)')`
- 토글 시 `documentElement.dataset.theme` 변경 + `localStorage.theme` 저장
- 네비 우측 🌙/☀️ 버튼

## 3. 레이아웃 구조

```
┌───────────────────────────────────────────────┐
│ NavBar:  ◆ devlog        [내 글] [글쓰기] [🌙]  │
├──────────┬────────────────────────────────────┤
│ Sidebar  │  Main                               │
│ 카테고리  │   페이지별 콘텐츠                    │
│ - 전체 42 │   (목록/상세/작성/로그인)            │
│ - 개발 28 │                                     │
│ 태그      │                                     │
└──────────┴────────────────────────────────────┘
```

- **공통 레이아웃 컴포넌트** `Layout`(NavBar + Sidebar + `<Outlet/>` 또는 children).
- **NavBar**: 브랜드(홈 링크), 우측에 로그인 상태별 메뉴(내 글/글쓰기/로그아웃 또는 로그인/회원가입) + 테마 토글.
- **Sidebar**(`CategorySidebar`):
  - "카테고리" 섹션: `전체 글` + 각 카테고리, 옆에 글 개수, 현재 선택 인디고 하이라이트. 클릭 → 해당 카테고리 필터(목록으로 이동, `?categoryId=`).
  - "태그" 섹션: `/api/tags` 목록을 칩으로. 클릭 → `?tag=`.
- **반응형**: 데스크톱(≥768px) 사이드바 고정. 모바일(<768px)에선 사이드바가 메인 위로 쌓이거나 가로 스크롤 칩 줄로 축소(구현 단순화를 위해 "위로 쌓기" 채택).

## 4. 페이지별 디자인

기능은 그대로, 스타일만 토큰 기반으로 교체.

- **글 목록(PostListPage)**: 상단 검색창 + 정렬 드롭다운(카테고리 필터는 사이드바로 이동). 카드: 카테고리 배지 + 제목 + 메타(✍️작성자·날짜·👁·❤️·💬) + 태그 칩. 페이지네이션은 가운데 정렬 버튼.
- **글 상세(PostDetailPage)**: 카드형 본문(카테고리 배지/제목/메타/본문/태그). 좋아요·수정·삭제 버튼. 댓글 영역도 같은 카드 톤. 태그 클릭 → `?tag=`.
- **글 작성/수정(PostFormPage)**: surface 카드 안의 폼. input/textarea/select 토큰 스타일(focus 시 인디고 보더).
- **내 글(MyPostsPage)**: 목록과 동일 카드 스타일.
- **로그인/회원가입**: 가운데 정렬된 좁은 카드(약 360px) 폼.

## 5. 컴포넌트 스타일 토큰(요약)

- 버튼 `.btn`: `background:var(--accent); color:#fff; radius:9px`. variant: `.secondary`(surface+border), `.danger`(빨강).
- 카드 `.card`: `surface + border + radius:var(--radius) + shadow`. hover 시 보더를 accent로(목록 항목).
- 카테고리 배지 `.cat-badge`: `accent-weak` 배경 + `accent` 글자.
- 태그 칩 `.tag`: `bg + border + muted`, clickable는 hover 시 accent.
- 입력 `input/textarea/select`: surface + border + radius, focus 시 `border-color:var(--accent)`.

## 6. 백엔드 보조 변경 (최소)

- **카테고리별 글 개수**: 사이드바 카운트용. `CategoryResponse`에 `postCount` 추가(서비스에서 `postRepository.countByCategory_Id` 또는 group 집계). 작은 변경.
  - 새 Repository 메서드: `long countByCategory_Id(Long categoryId)` (PostRepository).
- 그 외 엔드포인트 변경 없음. 태그 위젯은 기존 `/api/tags` 사용.

## 7. 영향 범위 / 파일

- 신규: `src/components/Layout.jsx`, `src/components/CategorySidebar.jsx`, `src/theme/useTheme.js`(또는 ThemeContext)
- 수정: `src/App.jsx`(Layout으로 라우트 감싸기 + 테마 토글), `src/styles.css`(토큰화 전면 개편), 각 페이지(`PostListPage`/`PostDetailPage`/`PostFormPage`/`MyPostsPage`/`LoginPage`/`SignupPage`) 클래스/구조 정리, `src/pages/PostListPage`에서 카테고리 필터는 사이드바와 연동.
- 백엔드: `CategoryResponse`(+postCount), `CategoryService`/`PostRepository`(count).

## 8. 검증 방법

- dev 모드(`bootRun` + `npm run dev`)로 띄워 브라우저 확인:
  - 라이트/다크 토글 동작 + 새로고침 후 유지(localStorage)
  - 사이드바 카테고리 클릭 → 필터, 카운트 표시
  - 각 페이지가 토큰 스타일로 일관되게 보임
  - 모바일 폭에서 사이드바가 위로 쌓이고 깨지지 않음
- 기존 기능(검색/정렬/페이징/좋아요/댓글/조회수/권한)이 그대로 동작하는지 회귀 확인.

## 9. 비고

- 순수 프론트 디자인 개편 + 카테고리 카운트용 소규모 백엔드 추가에 한정. 기능 추가는 별도 작업.
- k8s/compose 이미지에는 영향 없음(재빌드만 하면 반영).

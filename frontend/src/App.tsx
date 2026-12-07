// 공통 레이아웃(상단 헤더 + 좌측 메뉴)과 화면 라우팅
import { NavLink, Navigate, Route, Routes } from 'react-router-dom'
import CompanyPage from './features/company/CompanyPage'

const MENUS = [
  { to: '/companies', label: '거래상대방' },
  // 딜 목록, 결재함 등은 기능을 만들 때 여기에 추가
]

export default function App() {
  return (
    <div className="layout">
      <header className="header">
        <span className="logo">deal-flow</span>
        <span className="user">딜 관리 시스템</span>
      </header>
      <div className="body">
        <nav className="sidebar" aria-label="주 메뉴">
          {MENUS.map((m) => (
            <NavLink key={m.to} to={m.to} className={({ isActive }) => (isActive ? 'active' : undefined)}>
              {m.label}
            </NavLink>
          ))}
        </nav>
        <main className="content">
          <Routes>
            <Route path="/" element={<Navigate to="/companies" replace />} />
            <Route path="/companies" element={<CompanyPage />} />
            <Route path="*" element={<p>페이지를 찾을 수 없습니다.</p>} />
          </Routes>
        </main>
      </div>
    </div>
  )
}

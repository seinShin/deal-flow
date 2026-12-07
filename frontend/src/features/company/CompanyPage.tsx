// 거래상대방 관리 화면 (화면 ID: COMP-001)
// 왼쪽: 검색 + 목록, 오른쪽: 등록/수정 폼
import { useState, type FormEvent } from 'react'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ApiError } from '../../api/client'
import {
  COMPANY_TYPE_OPTIONS,
  deleteCompany,
  fetchCompanies,
  formatBizRegNo,
  type Company,
  type CompanySearch,
} from '../../api/companies'
import CompanyForm from './CompanyForm'

const EMPTY_SEARCH: CompanySearch = { name: '', bizRegNo: '', companyType: '' }

export default function CompanyPage() {
  const queryClient = useQueryClient()

  // draft: 입력 중인 검색 조건, search: '조회' 버튼을 눌러 실제로 적용된 조건
  const [draft, setDraft] = useState<CompanySearch>(EMPTY_SEARCH)
  const [search, setSearch] = useState<CompanySearch>(EMPTY_SEARCH)
  const [page, setPage] = useState(0)

  // 오른쪽 폼 상태: 선택한 기업(수정) 또는 null(신규). formKey 를 바꾸면 폼이 초기화된다.
  const [selected, setSelected] = useState<Company | null>(null)
  const [formKey, setFormKey] = useState(0)

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['companies', search, page],
    queryFn: () => fetchCompanies(search, page),
    placeholderData: keepPreviousData, // 페이지 이동 중 목록이 깜빡이지 않게
  })

  const remove = useMutation({
    mutationFn: (id: number) => deleteCompany(id),
    onSuccess: () => {
      setSelected(null)
      setFormKey((k) => k + 1)
      return queryClient.invalidateQueries({ queryKey: ['companies'] })
    },
    onError: (e) => alert(e instanceof ApiError ? e.message : '삭제하지 못했습니다.'),
  })

  const handleSearch = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setSearch(draft)
    setPage(0)
  }

  const openNew = () => {
    setSelected(null)
    setFormKey((k) => k + 1)
  }

  const openEdit = (company: Company) => {
    setSelected(company)
    setFormKey((k) => k + 1)
  }

  const handleSaved = (saved: Company) => {
    setSelected(saved)
    setFormKey((k) => k + 1)
    void queryClient.invalidateQueries({ queryKey: ['companies'] })
  }

  const handleDelete = (company: Company) => {
    if (confirm(`'${company.name}'을(를) 삭제할까요?`)) {
      remove.mutate(company.id)
    }
  }

  const totalPages = data?.totalPages ?? 0

  return (
    <div className="page">
      <div className="page-title">
        <span className="screen-id">COMP-001</span>
        <h1>거래상대방 관리</h1>
      </div>

      <form className="panel search" onSubmit={handleSearch}>
        <label className="field">
          <span>기업명</span>
          <input
            value={draft.name}
            onChange={(e) => setDraft({ ...draft, name: e.target.value })}
            placeholder="기업명 입력"
          />
        </label>
        <label className="field">
          <span>사업자등록번호</span>
          <input
            value={draft.bizRegNo}
            onChange={(e) => setDraft({ ...draft, bizRegNo: e.target.value })}
            placeholder="000-00-00000"
          />
        </label>
        <label className="field">
          <span>기업유형</span>
          <select
            value={draft.companyType}
            onChange={(e) => setDraft({ ...draft, companyType: e.target.value as CompanySearch['companyType'] })}
          >
            <option value="">전체</option>
            {COMPANY_TYPE_OPTIONS.map((o) => (
              <option key={o.value} value={o.value}>
                {o.label}
              </option>
            ))}
          </select>
        </label>
        <div className="actions">
          <button type="button" className="btn" onClick={() => setDraft(EMPTY_SEARCH)}>
            초기화
          </button>
          <button type="submit" className="btn primary">
            조회
          </button>
        </div>
      </form>

      <div className="split">
        <section className="panel list">
          <div className="toolbar">
            <span>
              총 <strong>{data?.totalElements ?? 0}</strong>건
            </span>
            <button type="button" className="btn outline" onClick={openNew}>
              + 신규 등록
            </button>
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>기업명</th>
                  <th>사업자등록번호</th>
                  <th>기업유형</th>
                  <th>신용등급</th>
                  <th>담당자</th>
                  <th aria-label="관리" />
                </tr>
              </thead>
              <tbody>
                {isLoading && (
                  <tr>
                    <td colSpan={6} className="empty">
                      불러오는 중...
                    </td>
                  </tr>
                )}
                {isError && (
                  <tr>
                    <td colSpan={6} className="empty">
                      {error instanceof ApiError ? error.message : '목록을 불러오지 못했습니다.'}
                    </td>
                  </tr>
                )}
                {data && data.content.length === 0 && (
                  <tr>
                    <td colSpan={6} className="empty">
                      조회된 거래상대방이 없습니다.
                    </td>
                  </tr>
                )}
                {data?.content.map((c) => (
                  <tr key={c.id} className={selected?.id === c.id ? 'selected' : undefined}>
                    <td>
                      <button type="button" className="link" onClick={() => openEdit(c)}>
                        {c.name}
                      </button>
                    </td>
                    <td>{formatBizRegNo(c.bizRegNo)}</td>
                    <td>{c.companyTypeLabel}</td>
                    <td>{c.creditGrade ?? '-'}</td>
                    <td>{c.contactName ?? '-'}</td>
                    <td className="right">
                      <button
                        type="button"
                        className="btn small danger"
                        onClick={() => handleDelete(c)}
                        disabled={remove.isPending}
                      >
                        삭제
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {totalPages > 1 && (
            <nav className="pagination" aria-label="페이지 이동">
              <button type="button" disabled={page === 0} onClick={() => setPage(page - 1)} aria-label="이전 페이지">
                ‹
              </button>
              {Array.from({ length: totalPages }, (_, i) => (
                <button
                  type="button"
                  key={i}
                  className={i === page ? 'current' : undefined}
                  aria-current={i === page ? 'page' : undefined}
                  onClick={() => setPage(i)}
                >
                  {i + 1}
                </button>
              ))}
              <button
                type="button"
                disabled={page >= totalPages - 1}
                onClick={() => setPage(page + 1)}
                aria-label="다음 페이지"
              >
                ›
              </button>
            </nav>
          )}
        </section>

        <CompanyForm
          key={formKey}
          company={selected}
          onSaved={handleSaved}
          onCancel={openNew}
        />
      </div>
    </div>
  )
}

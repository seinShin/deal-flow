// 거래상대방 API 타입과 호출 함수. 백엔드 DTO 와 이름을 맞춘다.
import { request } from './client'

export type CompanyType = 'LARGE' | 'MID' | 'SMALL'

export const COMPANY_TYPE_OPTIONS: { value: CompanyType; label: string }[] = [
  { value: 'LARGE', label: '대기업' },
  { value: 'MID', label: '중견기업' },
  { value: 'SMALL', label: '중소기업' },
]

/* 신용 등급 */
export const CREDIT_GRADE_OPTIONS = ['AAA', 'AA+', 'AA', 'AA-', 'A+', 'A', 'A-', 'BBB+', 'BBB', 'BBB-']

export type Company = {
  id: number
  name: string
  bizRegNo: string
  companyType: CompanyType
  companyTypeLabel: string
  creditGrade: string | null
  contactName: string | null
  contactPhone: string | null
  memo: string | null
  createdAt: string
  updatedAt: string
}

export type CompanyRequest = {
  name: string
  bizRegNo: string
  companyType: CompanyType | ''
  creditGrade: string
  contactName: string
  contactPhone: string
  memo: string
}

export type PageResponse<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type CompanySearch = {
  name: string
  bizRegNo: string
  companyType: CompanyType | ''
}

export function fetchCompanies(search: CompanySearch, page: number, size = 10) {
  const params = new URLSearchParams({ page: String(page), size: String(size) })
  if (search.name.trim()) params.set('name', search.name.trim())
  if (search.bizRegNo.trim()) params.set('bizRegNo', search.bizRegNo.trim())
  if (search.companyType) params.set('companyType', search.companyType)
  return request<PageResponse<Company>>(`/api/companies?${params.toString()}`)
}

export function createCompany(body: CompanyRequest) {
  return request<Company>('/api/companies', { method: 'POST', body: JSON.stringify(toPayload(body)) })
}

export function updateCompany(id: number, body: CompanyRequest) {
  return request<Company>(`/api/companies/${id}`, { method: 'PUT', body: JSON.stringify(toPayload(body)) })
}

export function deleteCompany(id: number) {
  return request<void>(`/api/companies/${id}`, { method: 'DELETE' })
}

/** 화면 표시용: 1234567890 → 123-45-67890 */
export function formatBizRegNo(no: string) {
  return no.length === 10 ? `${no.slice(0, 3)}-${no.slice(3, 5)}-${no.slice(5)}` : no
}

// 선택하지 않은 기업유형('')은 null 로 보내야 백엔드 @NotNull 검증 메시지가 나온다
function toPayload(body: CompanyRequest) {
  return { ...body, companyType: body.companyType === '' ? null : body.companyType }
}

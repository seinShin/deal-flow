// 거래상대방 등록/수정 폼 (화면 ID: COMP-002)
// 수정할 기업이 바뀌면 부모가 key 를 바꿔서 이 컴포넌트를 새로 만든다 → 초기값이 다시 채워진다.
import { useState, type ChangeEvent, type FormEvent, type ReactNode } from 'react'
import { useMutation } from '@tanstack/react-query'
import { ApiError } from '../../api/client'
import {
  COMPANY_TYPE_OPTIONS,
  CREDIT_GRADE_OPTIONS,
  createCompany,
  formatBizRegNo,
  updateCompany,
  type Company,
  type CompanyRequest,
} from '../../api/companies'

type Props = {
  company: Company | null // null 이면 신규 등록
  onSaved: (saved: Company) => void
  onCancel: () => void
}

type FieldName = keyof CompanyRequest

function toForm(company: Company | null): CompanyRequest {
  return {
    name: company?.name ?? '',
    bizRegNo: company ? formatBizRegNo(company.bizRegNo) : '',
    companyType: company?.companyType ?? '',
    creditGrade: company?.creditGrade ?? '',
    contactName: company?.contactName ?? '',
    contactPhone: company?.contactPhone ?? '',
    memo: company?.memo ?? '',
  }
}

export default function CompanyForm({ company, onSaved, onCancel }: Props) {
  const [form, setForm] = useState<CompanyRequest>(() => toForm(company))
  const [errors, setErrors] = useState<Partial<Record<FieldName, string>>>({})
  const [formError, setFormError] = useState('')

  const mutation = useMutation({
    mutationFn: (body: CompanyRequest) => (company ? updateCompany(company.id, body) : createCompany(body)),
    onSuccess: (saved) => onSaved(saved),
    onError: (error) => {
      if (!(error instanceof ApiError)) {
        setFormError('서버에 연결하지 못했습니다.')
        return
      }
      // 백엔드 검증 실패(400): 각 입력칸 아래에 메시지 표시
      if (error.fieldErrors.length > 0) {
        const next: Partial<Record<FieldName, string>> = {}
        for (const fe of error.fieldErrors) {
          next[fe.field as FieldName] = fe.message
        }
        setErrors(next)
        return
      }
      // 사업자번호 중복(409): 해당 칸에 표시
      if (error.code === 'DUPLICATE_BIZ_REG_NO') {
        setErrors({ bizRegNo: error.message })
        return
      }
      setFormError(error.message)
    },
  })

  const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target
    setForm((prev) => ({ ...prev, [name]: value }))
    setErrors((prev) => ({ ...prev, [name]: undefined }))
  }

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setFormError('')
    setErrors({})
    mutation.mutate(form)
  }

  return (
    <form className="panel form" onSubmit={handleSubmit} noValidate>
      <div className="panel-title">
        <span className="screen-id">COMP-002</span>
        <h2>{company ? '거래상대방 수정' : '거래상대방 등록'}</h2>
      </div>

      <Field label="기업명" required error={errors.name}>
        <input name="name" value={form.name} onChange={handleChange} maxLength={100} />
      </Field>

      <Field label="사업자등록번호" required error={errors.bizRegNo}>
        <input name="bizRegNo" value={form.bizRegNo} onChange={handleChange} placeholder="123-45-67890" />
      </Field>

      <Field label="기업유형" required error={errors.companyType}>
        <select name="companyType" value={form.companyType} onChange={handleChange}>
          <option value="">선택</option>
          {COMPANY_TYPE_OPTIONS.map((o) => (
            <option key={o.value} value={o.value}>
              {o.label}
            </option>
          ))}
        </select>
      </Field>

      <Field label="신용등급" error={errors.creditGrade}>
        <select name="creditGrade" value={form.creditGrade} onChange={handleChange}>
          <option value="">선택</option>
          {CREDIT_GRADE_OPTIONS.map((g) => (
            <option key={g} value={g}>
              {g}
            </option>
          ))}
        </select>
      </Field>

      <div className="row-2">
        <Field label="담당자명" error={errors.contactName}>
          <input name="contactName" value={form.contactName} onChange={handleChange} maxLength={50} />
        </Field>
        <Field label="연락처" error={errors.contactPhone}>
          <input name="contactPhone" value={form.contactPhone} onChange={handleChange} placeholder="010-0000-0000" />
        </Field>
      </div>

      <Field label="비고" error={errors.memo}>
        <textarea name="memo" value={form.memo} onChange={handleChange} rows={3} maxLength={1000} />
      </Field>

      {formError && <p className="form-error">{formError}</p>}

      <div className="actions">
        <button type="button" className="btn" onClick={onCancel}>
          취소
        </button>
        <button type="submit" className="btn primary" disabled={mutation.isPending}>
          {mutation.isPending ? '저장 중...' : '저장'}
        </button>
      </div>
    </form>
  )
}

function Field({
  label,
  required,
  error,
  children,
}: {
  label: string
  required?: boolean
  error?: string
  children: ReactNode
}) {
  return (
    <label className={`field${error ? ' has-error' : ''}`}>
      <span>
        {label} {required && <em>*</em>}
      </span>
      {children}
      {error && <small className="field-error">{error}</small>}
    </label>
  )
}

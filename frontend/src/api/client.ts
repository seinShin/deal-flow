// 모든 API 호출이 거치는 공통 함수.
// 백엔드 에러 응답 { code, message, fieldErrors } 를 ApiError 로 바꿔서 던진다.

export type FieldError = {
  field: string
  message: string
}

type ErrorBody = {
  code?: string
  message?: string
  fieldErrors?: FieldError[]
}

export class ApiError extends Error {
  status: number
  code: string
  fieldErrors: FieldError[]

  constructor(status: number, code: string, message: string, fieldErrors: FieldError[]) {
    super(message)
    this.status = status
    this.code = code
    this.fieldErrors = fieldErrors
  }
}

export async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(path, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })

  // 204 No Content (삭제 성공 등) 는 본문이 없다
  if (res.status === 204) {
    return undefined as T
  }

  const body: unknown = await res.json().catch(() => null)

  if (!res.ok) {
    const err = (body ?? {}) as ErrorBody
    throw new ApiError(
      res.status,
      err.code ?? 'UNKNOWN',
      err.message ?? '요청을 처리하지 못했습니다.',
      err.fieldErrors ?? [],
    )
  }

  return body as T
}

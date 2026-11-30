# deal-flow ERD

딜 관리 시스템의 테이블 구조입니다. GitHub에서 열면 아래 Mermaid 코드가 그림으로 보입니다.

```mermaid
erDiagram
  COMPANIES ||--o{ DEALS : "거래상대방"
  USERS ||--o{ DEALS : "담당"
  DEALS ||--o{ DEAL_HISTORIES : "변경 이력"
  DEALS ||--o{ APPROVALS : "결재"
  DEALS ||--o{ ATTACHMENTS : "첨부"
  USERS ||--o{ APPROVALS : "요청/승인"
  USERS ||--o{ DEAL_HISTORIES : "변경자"
  USERS ||--o{ USER_GRID_SETTINGS : "그리드 설정"

  USERS {
    bigint id PK
    varchar login_id UK
    varchar password
    varchar name
    varchar department
    varchar role "ADMIN MANAGER VIEWER"
  }
  COMPANIES {
    bigint id PK
    varchar name
    varchar biz_reg_no UK
    varchar company_type
    varchar credit_grade
    varchar contact_name
    varchar contact_phone
    varchar memo
  }
  DEALS {
    bigint id PK
    varchar deal_no UK
    varchar name
    varchar product_type "LOAN INVEST GUARANTEE"
    bigint company_id FK
    bigint manager_id FK
    decimal amount
    varchar currency
    decimal interest_rate
    varchar rate_type
    varchar repayment_type
    decimal fee_rate
    date contract_date
    date maturity_date
    varchar status
    bigint version "낙관적 락"
  }
  DEAL_HISTORIES {
    bigint id PK
    bigint deal_id FK
    bigint changed_by FK
    varchar action
    varchar field_name
    varchar old_value
    varchar new_value
    datetime created_at
  }
  APPROVALS {
    bigint id PK
    bigint deal_id FK
    bigint requester_id FK
    bigint approver_id FK
    varchar status "PENDING APPROVED REJECTED"
    varchar comment
    datetime requested_at
    datetime processed_at
  }
  ATTACHMENTS {
    bigint id PK
    bigint deal_id FK
    varchar original_name
    varchar stored_path
    bigint file_size
    bigint uploaded_by FK
  }
  COMMON_CODES {
    bigint id PK
    varchar group_code
    varchar code
    varchar name
    int sort_order
    boolean use_yn
  }
  USER_GRID_SETTINGS {
    bigint id PK
    bigint user_id FK
    varchar grid_key
    json settings
  }
```

## 공통 컬럼

모든 테이블에 `created_at`, `updated_at`(DATETIME, NOT NULL)이 있습니다. 그림에서는 생략했고, JPA에서는 공통 부모 클래스 `BaseTimeEntity`와 Auditing으로 자동 기록합니다.

## 테이블 설명

| 테이블 | 설명 | 주요 제약 |
|---|---|---|
| `users` | 사용자와 역할(관리자/담당자/조회자) | `login_id` UNIQUE |
| `companies` | 거래상대방 기업 | `biz_reg_no` UNIQUE, 하이픈 없이 숫자 10자리로 저장 |
| `deals` | 딜(투자·대출·보증) 본문 | `deal_no` UNIQUE, `company_id`·`manager_id` FK, `version`으로 낙관적 락 |
| `deal_histories` | 딜 변경 이력 (누가, 언제, 무엇을) | `deal_id`·`changed_by` FK |
| `approvals` | 결재 요청과 처리 결과 | `deal_id`·`requester_id`·`approver_id` FK, 반려 시 `comment` 필수 |
| `attachments` | 딜 첨부파일 메타데이터 | `deal_id`·`uploaded_by` FK, 파일 본문은 스토리지에 저장 |
| `common_codes` | 상품유형, 딜 상태 등 코드값 | (`group_code`, `code`) UNIQUE, FK 없이 코드 문자열로 참조 |
| `user_grid_settings` | 사용자별 그리드 컬럼 설정 | (`user_id`, `grid_key`) UNIQUE |

## 상태값

- 딜 상태(`deals.status`): `DRAFT`(작성중) → `REQUESTED`(승인요청) → `APPROVED`(승인) / `REJECTED`(반려) → `CONTRACTED`(약정완료)
- 결재 상태(`approvals.status`): `PENDING` → `APPROVED` / `REJECTED`

## 구현 순서

1. `companies` (거래상대방 관리 CRUD)
2. `users` (로그인, 권한)
3. `deals`, `deal_histories`, `attachments` (딜 등록·상세)
4. `approvals` (결재함)
5. `common_codes`, `user_grid_settings` (관리자, 그리드 설정)

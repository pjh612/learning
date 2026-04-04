# 프로젝트 보완 권장 항목 및 방향

작성 시점: 2026-04-05

## 요약

| 영역 | 현재 상태 | 목표 |
| --- | --- | --- |
| 설계 | 9/10 | 유지 |
| 성능 | 7.5/10 | 8.5/10 |
| 테스트 커버리지 | 8/10 | 9+/10 |

---

## 1. 설계 (Design)

### IP-001. UseCase Bean 등록 방식 검토

- **대상:** `ProblemUseCaseConfiguration`
- **현황:** 수동 `@Bean` 등록으로 4개 use case를 명시적 조립
- **권장:** Spring `@Component` 스캔 + 생성자 주입으로 변경 가능 여부 검토
- **단, 현재 방식도 정당함:** 의존성 그래프가 명확히 보이고, 테스트에서 수동 조립이 용이하므로 그대로 유지해도 무방함
- **결정 보류:** 모듈이 커지면 `@Component` 스캔으로 전환하는 시점을 정의하는 기준 마련

### IP-002. AnswerSubmission 정규화 책임 위치 점검

- **대상:** `AnswerSubmission` record의 `multipleChoiceAnswers` 정규화 (distinct, sort)
- **현황:** domain 계층의 `AnswerSubmission` compact constructor에서 수행
- **권장:** 정규화 로직이 request DTO와 domain 사이에 분산되지 않도록 domain 진입점을 단일화
- **방향:** `AnswerSubmission`을 유일한 정규화 지점으로 명문화하고, `SubmitAnswerRequest`는 원시 값을 그대로 전달하도록 유지

---

## 2. 성능 (Performance)

### IP-003. 랜덤 문제 조회 2회 쿼리 최적화

- **대상:** `GetRandomProblemService` → `ProblemLoadPort.loadAvailableProblem()`
- **현황:** `countAvailableProblems()` 1회 + `findAvailableProblemIds(offset, 1)` 1회 = 총 2회 쿼리
- **문제점:** chapter당 문제 수가 많아지면 `OFFSET` 스캔 비용이 선형적으로 증가
- **권장 방향 (단기):**
  - `LIMIT 1 OFFSET ?` 대신 `id > ? ORDER BY id ASC LIMIT 1` 기반 cursor pagination 접근 검토
  - 후보 ID를 메모리에 캐시하고, 캐시 갱신 주기를 정의하는 방안 (예: `@Scheduled`)
- **권장 방향 (장기):**
  - Redis `SRANDMEMBER`로 후보 ID 집합을 관리하여 DB 없이 랜덤 선택
  - 문제 생성/삭제 시 Redis set 동기화

### IP-004. 통계 집계의 읽기-쓰기 경합 점검

- **대상:** `ProblemStatisticsJpaRepository.incrementCounts()`
- **현황:** 단일 JPQL `UPDATE SET count = count + ?`로 행 수준 잠금 획득 — 원자성 보장됨
- **점검 사항:** 동시 제출이 극도로 많은 상황에서 같은 행에 대한 row lock 경합이 병목이 될 수 있음
- **권장:** 현재는 문제없음. 문제당 동시 제출이 초당 수백 건 이상으로 예상되면, Redis `INCR`로 선 집계 후 DB batch flush 전략 검토

---

## 3. 테스트 커버리지 (Test Coverage)

### 현재 JaCoCo 지표

| 지표 | 수치 |
| --- | --- |
| Instruction | 90% (3,227 / 3,555) |
| Branch | 72% (141 / 194) |
| Line | 92% (719 / 781) |
| Method | 91% (215 / 237) |
| Class | 100% (80 / 80) |

### 커버리지 취약 패키지

| 패키지 | Instruction | Branch | 원인 |
| --- | --- | --- | --- |
| `domain.exception` | 56% | n/a | 예외 생성자/throw 경로 미커버 |
| `domain.model.vo` | 80% | 53% | 정규화 경로, 타입 불일치 예외 경로 미커버 |
| `common.exception` | 80% | n/a | 직접 throw 경로 미커버 (간접 커버만) |
| `api.exception` | 79% | 66% | 일부 handler 분기 미커버 |
| `infrastructure.persistence.jpa.adapter` | 80% | 83% | 단위 테스트 없음 (integration만) |

### IP-005. problem-infrastructure 단위 테스트 추가 (우선순위: 높음)

- **대상:** `ProblemLoadPersistenceAdapter`, `ProblemAttemptPersistenceAdapter`, `ChapterProgressPersistenceAdapter`, `ProblemStatisticsPersistenceAdapter`, `UserChapterValidationPersistenceAdapter`
- **현황:** 테스트 파일 0개. 통합테스트(`ProblemApiIntegrationTest`)로 간접 검증만 수행
- **문제점:**
  - adapter별 분기(예: `DataIntegrityViolationException` → `ConflictException` 번역)를 독립적으로 검증 불가
  - `ChapterProgressPersistenceAdapter`의 find-or-create 경합 처리 로직이 테스트되지 않음
- **권장 방향:**
  - `@DataJpaTest` + H2 기반 adapter 단위 테스트 작성
  - `ProblemAttemptPersistenceAdapter`: 정상 저장 + 중복 제출 시 `DataIntegrityViolationException` 번역 검증
  - `ChapterProgressPersistenceAdapter`: 존재하지 않을 때 자동 생성 + 경합 상황(`DataIntegrityViolationException` catch 후 재조회) 검증
  - `ProblemStatisticsPersistenceAdapter`: 통계 없음 → 빈 summary 반환 검증

### IP-006. domain.model.vo 분기 커버리지 향상 (우선순위: 높음)

- **대상:** `AnswerSubmission`, `UserAnswer` (sealed hierarchy), `Choice`
- **현황:** Branch 53%
- **권장 추가 케이스:**
  - `AnswerSubmission`: 빈 리스트 입력, 중복 번호 정규화 검증, null/음수 번호 입력
  - `MultipleChoiceUserAnswer.gradeBy(SubjectiveProblem)`: 타입 불일치 시 `InvalidAnswerException` throw
  - `SubjectiveUserAnswer.gradeBy(MultipleChoiceProblem)`: 타입 불일치 시 `InvalidAnswerException` throw
  - `Choice`: 번호 < 1, content blank 경로

### IP-007. domain.exception 커버리지 향상 (우선순위: 중간)

- **대상:** `DomainInvariantViolationException`, `DomainValidationException`, `InvalidAnswerException`
- **현황:** Instruction 56%
- **권장:**
  - `DomainInvariantViolationException` 생성자에서 `ErrorCode.DOMAIN_INVARIANT_VIOLATION` 설정 검증
  - `InvalidAnswerException` 생성자에서 `ErrorCode.INVALID_ANSWER` 설정 검증
  - 도메인 모델에서 이 예외들을 throw하는 경로를 직접 호출하는 테스트 케이스 추가

### IP-008. GlobalExceptionHandler 분기 커버리지 향상 (우선순위: 중간)

- **대상:** `GlobalExceptionHandler`
- **현황:** Branch 66%
- **권장 추가 케이스:**
  - `ConstraintViolationException` 처리 분기 (Bean Validation 경로 parameter 검증)
  - `DomainInvariantViolationException` 처리 분기 (500 응답 매핑)

### IP-009. common.exception 직접 커버리지 보완 (우선순위: 낮음)

- **대상:** `NotFoundException`, `ConflictException`, `NoAvailableProblemException`
- **현황:** Instruction 80% — integration test로 간접 커버되나 직접 생성/throw 테스트 없음
- **권장:** 각 예외의 `getCode()`가 올바른 `ErrorCode`를 반환하는지 단언하는 간단한 테스트 추가

---

## 우선순위 정리

| 순위 | 항목 | 난이도 | 영향 |
| --- | --- | --- | --- |
| 1 | IP-005. infrastructure 단위 테스트 | 중간 | 커버리지, 회귀 방지 |
| 2 | IP-006. domain.vo 분기 커버리지 | 낮음 | 커버리지, 도메인 신뢰도 |
| 3 | IP-007. domain.exception 커버리지 | 낮음 | 커버리지 |
| 4 | IP-008. GlobalExceptionHandler 분기 | 낮음 | 커버리지 |
| 5 | IP-003. 랜덤 조회 최적화 | 높음 | 성능 |
| 6 | IP-001. Bean 등록 방식 검토 | 낮음 | 유지보수성 |
| 7 | IP-002. 정규화 책임 명문화 | 낮음 | 일관성 |
| 8 | IP-004. 통계 경합 점검 | 낮음 | 성능 (장기) |
| 9 | IP-009. common.exception 커버리지 | 낮음 | 커버리지 |

---

## 향후 재검토 후보

- 테스트 커버리지 임계값(Instruction 90%, Branch 80%)을 Gradle `jacocoTestCoverageVerification`으로 강제할지 여부
- 성능 테스트(부하 테스트) 도입 여부
- CI/CD 파이프라인에 테스트 + 커버리지 리포트 자동 생성 연동

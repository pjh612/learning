# Learning Problem API

학습 플랫폼의 `단원별 문제 풀이`, `문제 제출`, `풀이 이력 조회`를 위한 Spring Boot API입니다. 객체 간 역할을 분리하고, 정답률은 제출 시점에 집계 테이블을 갱신하는 방식으로 조회 비용을 줄였습니다.

## 기술 스택

- Java 21
- Spring Boot 4.0.5
- Spring Web, Validation, JPA
- MySQL 8.4
- H2, JUnit 5, MockMvc
- Swagger UI (`/swagger-ui.html`)

## 실행 방법

### 1. 테스트 실행

```bash
./gradlew test
```

### 2. 로컬 실행

```bash
./gradlew :problem-api:bootRun
```

기본 DB 연결 정보는 아래와 같습니다.

- DB: `problem_api`
- USER: `learning`
- PASSWORD: `learning`

### 3. Docker Compose 실행

```bash
docker compose up --build
```

## 설계 포인트

- 상세 설계 결정 기록: [docs/architecture-decisions.md](docs/architecture-decisions.md)
- 멀티 모듈 구성
  - `problem-domain`: 도메인 모델, 값 객체, 도메인 예외, 에러 코드
  - `problem-application`: 유스케이스, 포트, command/query/result 모델
  - `problem-infrastructure`: JPA 엔티티, Spring Data repository, persistence adapter, 더미 데이터 초기화
  - `problem-api`: Spring Boot 진입점, web adapter, 예외 응답 매핑, 설정, 테스트

- `Problem`
  - 문제 본문, 해설, 문제 유형(객관식/주관식), 정답을 관리합니다.
- `ProblemChoice`
  - 객관식 5개 선택지를 별도 엔티티로 분리했습니다.
- `ProblemAttempt`
  - 사용자별 문제 제출 결과를 1회만 저장합니다.
  - `user_id + problem_id` unique 제약으로 중복 제출을 방지합니다.
- `ProblemStatistics`
  - 정답률 계산용 집계 테이블입니다.
  - 제출 시 `submitted_user_count`, `correct_user_count`를 갱신합니다.
  - 부분 정답은 오답으로 집계합니다.
- `UserChapterProgress`
  - 사용자와 단원 단위로 직전 건너뛴 문제를 보관합니다.
  - 다음 랜덤 조회 1회에서만 제외되도록, 문제를 다시 내려준 뒤 즉시 초기화합니다.

## API 요약

### 1. 랜덤 문제 조회

- `POST /api/problems/random`

```json
{
  "chapter_id": 1,
  "user_id": 1
}
```

### 2. 문제 건너뛰기

- `POST /api/problems/skip`

```json
{
  "chapter_id": 1,
  "user_id": 1,
  "problem_id": 10
}
```

### 3. 문제 제출

- `POST /api/problems/submit`

객관식 예시

```json
{
  "problem_id": 10,
  "user_id": 1,
  "multiple_choice_answers": [1, 3]
}
```

주관식 예시

```json
{
  "problem_id": 11,
  "user_id": 1,
  "subjective_answer": "JPA"
}
```

### 4. 풀이 이력 상세 조회

- `GET /api/problems/history?userId=1&problemId=10`

## 정답률 처리 기준

- 최소 30명 이상 제출한 문제만 정답률을 반환합니다.
- 30명 미만은 `null`입니다.
- 부분 정답은 정답률 계산에서 오답으로 처리합니다.
- 반올림 규칙은 `Math.round`를 사용해 정수 퍼센트로 반환합니다.

## 랜덤 조회 전략

- `ORDER BY RAND()`는 사용하지 않았습니다.
- 먼저 사용자가 아직 제출하지 않은 문제 수를 조회한 뒤, 랜덤 오프셋 1건만 가져오는 방식으로 구현했습니다.
- 즉시 스킵된 문제 1건만 제외하기 위해 `UserChapterProgress.lastSkippedProblemId`를 사용합니다.

## 검증 및 예외 처리

- 존재하지 않는 사용자/단원/문제는 `404`
- 더 이상 제공할 문제가 없으면 `404 NO_AVAILABLE_PROBLEM`
- 이미 제출한 문제 재제출/재건너뛰기는 `409`
- 문제 유형에 맞지 않는 답안 형식은 `400`
- 객관식에서 존재하지 않는 보기 번호를 선택하면 `400 INVALID_ANSWER`

## 테스트 범위

- 스킵 직후 랜덤 조회 시 직전 스킵 문제 제외
- 객관식 부분 정답 처리
- 30명 이상 통계의 반올림 정답률 조회
- 더 이상 조회 가능한 문제가 없을 때 예외 응답

## 추가 고려 사항

- 현재는 `problem-api / problem-application / problem-domain / problem-infrastructure` 멀티 모듈로 분리되어 있습니다.
- 운영 환경에서는 Flyway/Liquibase 기반 스키마 관리와 인덱스 튜닝을 추가하는 것이 적절합니다.
- 인증이 없으므로 `userId`를 직접 받지만, 실제 서비스에서는 인증 주체로 대체해야 합니다.

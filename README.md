# Learning Problem API

학습 플랫폼의 `단원별 문제 풀이`, `문제 제출`, `풀이 이력 조회`를 위한 Spring Boot API입니다. 객체 간 역할을 분리하고, 정답률은 제출 시점에 집계 테이블을 갱신하는 방식으로 조회 비용을 줄였습니다.

## 기술 스택

- 본 구현은 과제 요구사항에 맞춰 `Spring Boot`, `JPA`, `MySQL`을 중심으로 작성했습니다.
- Java 21
- Spring Boot 4.0.5
- Spring Web, Validation, JPA
- MySQL 8.4
- H2, JUnit 5, MockMvc
- Swagger UI (`/swagger-ui.html`)

## 프로젝트 구조

- `problem-domain`
  - 도메인 모델, 값 객체, 도메인 예외, 에러 코드
- `problem-application`
  - 유스케이스, 포트, command/query/result 모델
- `problem-infrastructure`
  - JPA 엔티티, Spring Data repository, persistence adapter, 더미 데이터 초기화
- `problem-api`
  - Spring Boot 진입점, web adapter, 예외 응답 매핑, 설정, 테스트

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

## 더미 데이터

- 기본 설정에서 `app.dummy-data.enabled: true` 이므로 로컬 기동 시 더미 데이터가 적재됩니다.
- 테스트 환경에서는 별도 설정으로 비활성화되어 있습니다.
- 더미 데이터는 다음 확인 용도로 사용합니다.
  - Swagger/HTTP 테스트
  - 정답률 조건(30명 이상) 확인
  - 객관식/주관식 시나리오 확인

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

## 설계 개요

### 핵심 도메인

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

### 객체지향 모델링

- 문제는 `Problem` 추상 타입과 `MultipleChoiceProblem`, `SubjectiveProblem` 하위 타입으로 모델링했습니다.
- 채점 규칙, 답안 형식 검증, 불변식은 가능한 한 도메인 객체 내부에 두었습니다.
- 객관식과 주관식의 차이를 `if/switch`로 분기하기보다, 문제 타입별 다형성으로 처리하도록 설계했습니다.
- aggregate 간 참조는 객체 직접 참조보다 `UserId`, `ProblemId`, `ChapterId` 같은 ID 값 객체로 표현해 경계를 명확히 했습니다.

### 계층과 모듈 경계

- `problem-domain`
  - 순수 도메인 모델과 비즈니스 규칙
- `problem-application`
  - 유스케이스, port, command/query/result
- `problem-infrastructure`
  - JPA 엔티티, repository, persistence adapter, 더미 데이터 초기화
- `problem-api`
  - HTTP 요청/응답 DTO, controller, 예외 응답, Swagger

이 구조를 선택한 이유는 다음과 같습니다.

- 도메인 모델이 Spring, JPA, HTTP를 직접 알지 않게 하기 위함
- 웹 표현 형식과 비즈니스 유스케이스를 분리하기 위함
- 테스트 대상을 domain/application/api 단위로 나누기 위함

## 정답률과 정합성

### 정답률 처리 기준

- 최소 30명 이상 제출한 문제만 정답률을 반환합니다.
- 30명 미만은 `null`입니다.
- 부분 정답은 정답률 계산에서 오답으로 처리합니다.
- 반올림 규칙은 `Math.round`를 사용해 정수 퍼센트로 반환합니다.

### 중복 제출 방지

- 같은 사용자-같은 문제는 한 번만 제출할 수 있습니다.
- 애플리케이션 레벨에서 먼저 중복 여부를 확인합니다.
- 최종 방어선은 DB의 `user_id + problem_id` unique constraint입니다.
- 즉, 동시 요청이 들어와도 마지막에는 DB가 중복 저장을 막습니다.

이 구조를 선택한 이유:

- 애플리케이션 선검사만으로는 race condition을 완전히 막을 수 없기 때문
- 최종 정합성은 DB 제약조건이 가장 확실하기 때문

### 정답률 집계의 원자성

- 정답률은 제출 이력을 매번 집계하지 않고 `problem_statistics` 테이블의 카운터를 사용합니다.
- 제출 시 `submitted_user_count`, `correct_user_count`를 원자적으로 증가시키는 update를 수행합니다.
- 부분 정답은 `correct_user_count` 증가 대상에서 제외합니다.

이 구조를 선택한 이유:

- 제출 이력 전체를 매번 `count` 하면 읽기 비용이 커짐
- 집계 카운터를 제출 시점에 갱신하면 조회는 매우 가벼워짐
- `count = count + 1` 형태의 update는 동시 제출 상황에서도 정합성을 유지하기 좋음

### 확장 전략

정답률 집계 트래픽이 더 커질 경우에는 현재 DB 직접 update 방식 대신 집계 반영을 DB 밖으로 분리하는 전략을 고려할 수 있습니다.

- Redis + batch
  - 제출 시점에는 Redis 카운터만 빠르게 증가시키고, 스케줄러가 주기적으로 집계값을 DB에 반영하는 방식입니다.
  - 장점: 정답률 반영 속도가 빠르고, DB update 빈도를 줄여 부하를 완화할 수 있습니다.
  - 한계: Redis는 휘발성 저장소이므로 `AOF/RDB` 같은 백업 정책이 필요하고, 장애 상황을 대비해 `problem_attempts`를 source of truth로 두고 집계 테이블을 주기적으로 재동기화하는 전략이 필요합니다.

- message broker 활용
  - 제출 시 `문제풀이 이벤트`를 Kafka 같은 broker에 적재하고, batch consumer가 여러 이벤트를 모아 `submitted += N`, `correct += M` 형태로 DB에 반영하는 방식입니다.
  - 장점: 이벤트를 모아 한 번에 반영할 수 있어 DB update 횟수를 줄이기 좋고, 이벤트 로그를 장기 보관하며 재처리 근거로 활용할 수 있습니다.
  - 한계: 소비와 배치 반영 구간이 필요하므로 정답률 반영 실시간성은 Redis보다 떨어질 수 있습니다.
  - 주의: DB 저장은 성공했는데 이벤트 발행이 실패하거나, 반대로 이벤트는 발행됐는데 DB 트랜잭션이 롤백되는 문제가 생길 수 있습니다. 이런 경우에는 `transactional outbox pattern`을 적용해 DB 변경과 이벤트 발행의 원자성을 보장하는 방법을 고려할 수 있습니다.

- Redis + message broker
  - Redis로는 즉시성 있는 카운터 반영을 확보하고, broker로는 문제풀이 이벤트를 영구 저장하면서 batch consumer가 DB 반영을 담당하게 할 수 있습니다.
  - 장점: 사용자에게는 Redis 기반의 빠른 정답률 반영을 제공하면서, DB에는 배치 update만 반영해 부하를 낮출 수 있습니다.
  - 장점: 장애가 발생해도 Kafka 이벤트나 `problem_attempts`를 기준으로 재집계/복구할 수 있어 Redis 단독 구조보다 내구성이 높습니다.
  - 한계: 세 방식 중 운영 복잡도가 가장 높고, Redis 값, 이벤트 로그, 최종 DB 집계값 간의 동기화 정책을 명확히 가져가야 합니다.

### 스킵 상태의 정합성

- `UserChapterProgress`는 “직전 스킵 문제 1건”만 관리합니다.
- 이 값은 다음 랜덤 조회 직후 즉시 비웁니다.
- 즉, 요구사항의 “바로 직전에 건너뛴 문제만 다음 1회 제외”를 만족하도록 최소 상태만 저장합니다.

같은 사용자가 같은 chapter에서 동시에 여러 요청을 보내는 경우까지 강하게 직렬화하지는 않았습니다. 이 값은 핵심 정답률 통계보다 중요도가 낮고, 현재 과제 범위에서는 과도한 락보다 단순한 구조를 우선했습니다.

## 랜덤 조회 전략

- 먼저 사용자가 아직 제출하지 않은 문제 수를 조회한 뒤, 랜덤 오프셋 1건만 가져오는 방식으로 구현했습니다.
- 즉시 스킵된 문제 1건만 제외하기 위해 `UserChapterProgress.lastSkippedProblemId`를 사용합니다.
- 랜덤 조회에 직접적으로 사용되는 주요 인덱스는 아래와 같습니다.
  - `problems(chapter_id, id)`
  - `problem_attempts(user_id, problem_id)` unique

### 장점

- 미풀이 문제 집합 기준의 균등 랜덤을 단순하게 보장할 수 있습니다.
- 랜덤 선택 정책이 명확하고, chapter별 문제 수가 아주 크지 않은 환경에서는 구현 복잡도 대비 충분히 실용적입니다.
- 문제 조회 조건이 `chapter_id`, `problem_id`, `user_id` 중심이라 인덱스 효율을 비교적 잘 활용할 수 있습니다.

### 실행 비용과 인덱스 효율

- 랜덤 문제 조회는 크게 두 단계입니다.
  - 현재 사용자가 풀 수 있는 문제 수 조회
  - 랜덤 offset 위치의 문제 1건 조회
- `count` 쿼리에서는 먼저 `problems(chapter_id, id)` 인덱스로 특정 chapter 구간에 빠르게 진입한 뒤, chapter 안의 각 문제에 대해 `problem_attempts(user_id, problem_id)` 인덱스로 “이미 푼 문제인지”를 확인합니다.
- `offset` 조회도 같은 방식으로 chapter 범위를 따라가며 후보를 세다가, 랜덤으로 선택된 위치의 문제 1건을 찾습니다.
- 즉, 두 인덱스 모두 적절히 활용되지만 조회 로직 특성상 chapter 내 문제 후보 전체에 대해 반복 확인이 발생합니다.
- 따라서 전체 테이블 풀스캔보다는 `chapter 범위 스캔 + 사용자 풀이 이력 anti-join`에 가까운 실행 계획을 기대할 수 있지만, 후보 수가 많아질수록 누적 비용은 함께 증가합니다.

### 한계

- 인덱스 lookup 1회 자체는 빠르지만, chapter 내 문제 수가 많아지면 그 확인을 많은 문제에 대해 반복해야 합니다.
- 예를 들어 chapter 안에 문제 후보가 30,000건 남아 있고, 랜덤 offset이 뒤쪽 값으로 선택되면 DB는 그 위치까지 후보를 앞에서부터 세어가며 접근해야 합니다.
- 즉, 인덱스를 타더라도 chapter 내 데이터가 만 단위 이상으로 커지면 `count`와 `offset` 단계 모두에서 성능 저하가 발생할 수 있습니다.
- 따라서 현재 방식은 chapter당 수백~수천 건 규모에서는 충분히 합리적이지만, chapter당 문제 수가 수만 건으로 증가하고 랜덤 조회 요청이 빈번한 상황에서는 병목 가능성을 염두에 두어야 합니다.

### 간단 벤치마크

- 측정 대상: `POST /api/problems/random`
- 측정 도구: `k6`
- 측정 스크립트
  - `docs/k6-random-problem-high.js`
  - `docs/k6-random-problem-constant.js`
- 대용량 적재 스크립트
  - `docs/seed-large-random-benchmark.sql`

로컬 환경에서 chapter 1에 객관식 문제 `30,000`건, 선택지 `150,000`건, 통계 row `30,000`건을 적재한 뒤 랜덤 조회만 별도로 측정했습니다.

- `300 RPS` 고정, 20초
  - 실제 처리량 `299.77 RPS`
  - 실패율 `0%`
  - `p95 163ms`
- `400 RPS` 고정, 20초
  - 실제 처리량 `383.44 RPS`
  - 실패율 `0%`
  - dropped iterations `138`
  - `p95 497ms`
- `200 → 400 → 600 RPS` 램프, 30초
  - 실제 처리량 `293.59 RPS`
  - 실패율 `0%`
  - dropped iterations `586`
  - `p95 1.52s`

즉, 현재 로컬 환경과 현재 쿼리 구조에서는 chapter당 `30,000`문제 기준 랜덤 조회가 대략 `300 RPS` 수준까지는 비교적 안정적이었고, `400 RPS`부터는 지연시간과 dropped iteration이 증가하기 시작했습니다. `600 RPS` 목표 구간에서는 명확히 여유가 줄어드는 것을 확인했습니다.

현재 설계가 유효한 범위는 위 벤치마크 기준으로 보면 다음 정도로 정리할 수 있습니다.

- chapter당 문제 수가 수백~수천 건일 때는 현재 구조가 충분히 실용적입니다.
- chapter당 문제 수가 `30,000`건 수준으로 커지면, 로컬 기준 랜덤 조회는 대략 `300 RPS`까지는 비교적 안정적이었고 `400 RPS`부터는 한계 징후가 나타났습니다.
- 즉 현재 구조는 정확성과 구현 단순성을 우선한 1차 설계이며, chapter당 문제 수가 더 커지거나 랜덤 조회 트래픽이 이보다 높아지는 환경에서는 사용자별 후보 집합 테이블, 캐시 기반 random access 구조, 읽기/쓰기 분리 같은 전략을 함께 검토하는 것이 더 적절합니다.

### 확장 전략

#### Redis 기반 랜덤 선택

chapter별 미풀이 문제 ID 집합을 Redis `SET`에 유지하고, `SRANDMEMBER`으로 O(1) 랜덤 선택합니다.

- 구조
  - chapter당 Redis key: `available:{chapter_id}` (미풀이 문제 ID 집합)
  - 랜덤 조회: `SRANDMEMBER available:{chapter_id}`
  - 제출 시: `SREM available:{chapter_id} {problem_id}`
- 장점: DB 쿼리 없이 메모리에서 O(1)로 랜덤 선택. 문제 수 증가와 무관하게 일정한 응답 시간.
- 한계: Redis에 전체 문제 ID를 유지해야 하므로 메모리 사용량이 문제 수에 비례합니다. Redis 장애 시 DB fallback 경로가 필요합니다.

#### 사용자별 후보 테이블 유지 (대안)

`user_chapter_available_problems(user_id, chapter_id, problem_id)` 형태의 materialized view를 유지합니다.

- 구조
  - 사용자가 문제를 제출하면 해당 row를 삭제합니다.
  - 랜덤 조회는 이 테이블에서 `COUNT` + `LIMIT 1 OFFSET ?`로 수행합니다.
- 장점: Redis 없이 DB만으로 동작하며, 이미 푼 문제가 애초에 테이블에 없으므로 `NOT EXISTS` 서브쿼리가 불필요합니다.
- 한계: 제출 시마다 이 테이블에서도 DELETE가 발생하므로 쓰기 부하가 증가합니다. 전체 사용자 × 챕터 수만큼 row가 존재하므로 테이블 크기 관리가 필요합니다.

## 검증 및 예외 처리

- 존재하지 않는 사용자/단원/문제는 `404`
- 더 이상 제공할 문제가 없으면 `404 NO_AVAILABLE_PROBLEM`
- 이미 제출한 문제 재제출/재건너뛰기는 `409`
- 문제 유형에 맞지 않는 답안 형식은 `400`
- 객관식에서 존재하지 않는 보기 번호를 선택하면 `400 INVALID_ANSWER`

## 테스트 범위

- domain 단위 테스트
  - 객관식/주관식 채점 규칙
  - 부분 정답 판정
  - 보기 번호 범위 검증
  - 진행 상태와 제출 aggregate 불변식
- application 단위 테스트
  - 랜덤 조회, 스킵, 제출, 이력 조회 유스케이스의 핵심 분기
  - 중복 제출, 이력 없음, 더 이상 문제 없음 같은 실패 경로
- application 통합 테스트
  - 스킵 후 다음 1회 제외와 이후 재후보화 같은 유스케이스 상태 전이
  - 제출 후 이력 조회와 정답률 반영처럼 여러 port가 함께 동작하는 흐름
- infrastructure 통합 테스트
  - 랜덤 조회용 제외 조건 쿼리
  - 중복 제출 unique constraint 동작
  - 정답률 집계 update와 더미 데이터 초기화
- api 슬라이스 테스트
  - 요청 validation
  - 잘못된 입력이 `ProblemDetail` 오류 응답으로 변환되는지 검증

-- ============================================
-- MySQL Benchmark Script
-- 챕터당 30,000문제 + 15,000건 제출 상태
-- 실행계획 + 실행시간 측정
-- ============================================
-- 사용법:
--   docker exec -i learning-mysql mysql -u learning -plearning problem_api < benchmark.sql 2>&1 | tee benchmark-result.txt
-- ============================================

DROP TABLE IF EXISTS problem_attempts, problem_choices, problem_statistics, user_chapter_progress, problems, chapters, learning_users;

CREATE TABLE learning_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE chapters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    explanation VARCHAR(2000) NOT NULL,
    multiple_choice_answer_numbers VARCHAR(100),
    subjective_answer_text VARCHAR(500),
    INDEX idx_problems_chapter_id_id (chapter_id, id)
) ENGINE=InnoDB;

CREATE TABLE problem_choices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    problem_id BIGINT NOT NULL,
    choice_number INT NOT NULL,
    content VARCHAR(500) NOT NULL,
    INDEX idx_problem_choices_problem_id (problem_id)
) ENGINE=InnoDB;

CREATE TABLE problem_statistics (
    problem_id BIGINT PRIMARY KEY,
    submitted_user_count BIGINT NOT NULL DEFAULT 0,
    correct_user_count BIGINT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE problem_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    answer_status VARCHAR(20) NOT NULL,
    multiple_choice_user_answers VARCHAR(100),
    subjective_user_answer VARCHAR(500),
    submitted_at DATETIME NOT NULL,
    UNIQUE KEY uk_problem_attempt_user_problem (user_id, problem_id),
    INDEX idx_problem_attempts_user_problem (user_id, problem_id)
) ENGINE=InnoDB;

CREATE TABLE user_chapter_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    last_skipped_problem_id BIGINT,
    UNIQUE KEY uk_user_chapter_progress (user_id, chapter_id)
) ENGINE=InnoDB;

INSERT INTO learning_users (id, name) VALUES (1, 'bench-user');
INSERT INTO chapters (id, name) VALUES (1, 'Java Basic'), (2, 'Spring & JPA');

-- ============================================
-- 데이터 적재 (stored procedure)
-- ============================================
SET @@cte_max_recursion_depth = 50000;

DELIMITER //
DROP PROCEDURE IF EXISTS sp_seed_benchmark //
CREATE PROCEDURE sp_seed_benchmark()
BEGIN
    -- 문제 30,000건 (객관식 21,000 + 주관식 9,000)
    INSERT INTO problems (chapter_id, type, content, explanation, multiple_choice_answer_numbers, subjective_answer_text)
    SELECT 1,
           IF(n < 21000, 'MULTIPLE_CHOICE', 'SUBJECTIVE'),
           CONCAT('문제 ', n),
           CONCAT('해설 ', n),
           IF(n < 21000, '1,2', NULL),
           IF(n >= 21000, CONCAT('정답', n), NULL)
    FROM (
        WITH RECURSIVE nums(n) AS (
            SELECT 0 UNION ALL SELECT n+1 FROM nums WHERE n < 29999
        ) SELECT n FROM nums
    ) t;

    SELECT CONCAT('문제 적재 완료: ', COUNT(*), '건') AS '' FROM problems;

    -- 선택지 105,000건 (객관식 21,000 × 5)
    INSERT INTO problem_choices (problem_id, choice_number, content)
    SELECT p.id, c.n, CONCAT('선지', c.n)
    FROM (
        WITH RECURSIVE nums(n) AS (
            SELECT 1 UNION ALL SELECT n+1 FROM nums WHERE n < 5
        ) SELECT n FROM nums
    ) c
    JOIN problems p ON p.type = 'MULTIPLE_CHOICE';

    SELECT CONCAT('선택지 적재 완료: ', COUNT(*), '건') AS '' FROM problem_choices;

    -- 통계 30,000건
    INSERT INTO problem_statistics (problem_id, submitted_user_count, correct_user_count)
    SELECT id, 0, 0 FROM problems;

    SELECT CONCAT('통계 적재 완료: ', COUNT(*), '건') AS '' FROM problem_statistics;

    -- 제출 이력 15,000건
    INSERT INTO problem_attempts (user_id, problem_id, answer_status, multiple_choice_user_answers, subjective_user_answer, submitted_at)
    SELECT 1, p.id, 'WRONG', NULL, NULL, '2026-04-05 00:00:00'
    FROM (
        WITH RECURSIVE nums(n) AS (
            SELECT 1 UNION ALL SELECT n+1 FROM nums WHERE n < 15000
        ) SELECT n FROM nums
    ) t
    JOIN problems p ON p.id = t.n;

    UPDATE problem_statistics SET submitted_user_count = 1 WHERE problem_id <= 15000;

    SELECT CONCAT('제출 이력 적재 완료: ', COUNT(*), '건') AS '' FROM problem_attempts;
END //
DELIMITER ;

SELECT '========== 데이터 적재 시작 ==========' AS '';
CALL sp_seed_benchmark();
DROP PROCEDURE IF EXISTS sp_seed_benchmark;
SELECT '==========================================' AS '';

SET @chapter_id = 1;
SET @user_id = 1;

-- ============================================
-- 인덱스 확인
-- ============================================
SELECT '========== 인덱스 확인 ==========' AS '';
SELECT TABLE_NAME, INDEX_NAME, COLUMN_NAME, SEQ_IN_INDEX, NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'problem_api'
  AND TABLE_NAME IN ('problems', 'problem_attempts', 'problem_statistics')
  AND INDEX_NAME != 'PRIMARY'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;
SELECT '==========================================' AS '';

-- ============================================
-- EXPLAIN ANALYZE
-- ============================================
SELECT '========== [15,000건 제출] EXPLAIN ANALYZE countAvailableProblems ==========' AS '';
EXPLAIN ANALYZE
SELECT count(p.id)
FROM problems p
WHERE p.chapter_id = @chapter_id
  AND p.id NOT IN (
      SELECT pa.problem_id
      FROM problem_attempts pa
      WHERE pa.user_id = @user_id
  );
SELECT '' AS '';
SELECT '==========================================' AS '';

SELECT '========== [15,000건 제출] EXPLAIN ANALYZE findAvailableProblemIds offset=0 ==========' AS '';
EXPLAIN ANALYZE
SELECT p.id
FROM problems p
WHERE p.chapter_id = @chapter_id
  AND p.id NOT IN (
      SELECT pa.problem_id
      FROM problem_attempts pa
      WHERE pa.user_id = @user_id
  )
ORDER BY p.id
LIMIT 1 OFFSET 0;
SELECT '' AS '';
SELECT '==========================================' AS '';

SELECT '========== [15,000건 제출] EXPLAIN ANALYZE findAvailableProblemIds offset=7500 ==========' AS '';
EXPLAIN ANALYZE
SELECT p.id
FROM problems p
WHERE p.chapter_id = @chapter_id
  AND p.id NOT IN (
      SELECT pa.problem_id
      FROM problem_attempts pa
      WHERE pa.user_id = @user_id
  )
ORDER BY p.id
LIMIT 1 OFFSET 7500;
SELECT '' AS '';
SELECT '==========================================' AS '';

SELECT '========== [15,000건 제출] EXPLAIN ANALYZE findAvailableProblemIds offset=14999 ==========' AS '';
EXPLAIN ANALYZE
SELECT p.id
FROM problems p
WHERE p.chapter_id = @chapter_id
  AND p.id NOT IN (
      SELECT pa.problem_id
      FROM problem_attempts pa
      WHERE pa.user_id = @user_id
  )
ORDER BY p.id
LIMIT 1 OFFSET 14999;
SELECT '' AS '';
SELECT '==========================================' AS '';

SELECT '========== EXPLAIN FORMAT=TREE incrementCounts ==========' AS '';
EXPLAIN FORMAT=TREE
UPDATE problem_statistics ps
SET ps.submitted_user_count = ps.submitted_user_count + 1,
    ps.correct_user_count = ps.correct_user_count + 1
WHERE ps.problem_id = 15001;
SELECT '==========================================' AS '';

-- ============================================
-- 벤치마크 (SELECT 결과에 실행시간 주석)
-- ============================================
SELECT '========== 실행시간 벤치마크 (20회 반복) ==========' AS '';

-- count × 20
SELECT '[BENCH] countAvailableProblems × 20' AS '';
SELECT count(p.id) AS result FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);
SELECT count(p.id) FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id);

-- offset=0 × 20
SELECT '[BENCH] findAvailableProblemIds offset=0 × 20' AS '';
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 0;

-- offset=7500 × 20
SELECT '[BENCH] findAvailableProblemIds offset=7500 × 20' AS '';
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 7500;

-- offset=14999 × 20
SELECT '[BENCH] findAvailableProblemIds offset=14999 × 20' AS '';
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;
SELECT p.id FROM problems p WHERE p.chapter_id = @chapter_id AND p.id NOT IN (SELECT pa.problem_id FROM problem_attempts pa WHERE pa.user_id = @user_id) ORDER BY p.id LIMIT 1 OFFSET 14999;

-- incrementCounts × 20
SELECT '[BENCH] incrementCounts × 20' AS '';
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count + 1, correct_user_count = correct_user_count + 1 WHERE problem_id = 5001;
UPDATE problem_statistics SET submitted_user_count = submitted_user_count - 1, correct_user_count = correct_user_count - 1 WHERE problem_id = 5001;

SELECT '========== 벤치마크 완료 ==========' AS '';
SELECT 'MySQL 출력에서 각 쿼리 실행시간은 클라이언트 메시지로 확인하세요.' AS '';
SELECT '정리: DROP TABLE IF EXISTS problem_attempts, problem_choices, problem_statistics, user_chapter_progress, problems, chapters, learning_users;' AS '';

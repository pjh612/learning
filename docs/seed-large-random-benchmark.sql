INSERT INTO learning_users (id, name)
VALUES (1, 'benchmark-user');

INSERT INTO chapters (id, name)
VALUES (1, 'benchmark-chapter');

SET @@cte_max_recursion_depth = 40000;

INSERT INTO problems (
    chapter_id,
    type,
    content,
    explanation,
    multiple_choice_answer_numbers,
    subjective_answer_text
)
WITH RECURSIVE nums(n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1
    FROM nums
    WHERE n < 30000
)
SELECT
    1,
    'MULTIPLE_CHOICE',
    CONCAT('benchmark problem ', n),
    CONCAT('benchmark explanation ', n),
    '1',
    NULL
FROM nums;

INSERT INTO problem_choices (problem_id, choice_number, content)
SELECT
    p.id,
    c.choice_number,
    CONCAT('choice ', c.choice_number)
FROM problems p
JOIN (
    SELECT 1 AS choice_number
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
) c
    ON 1 = 1
WHERE p.chapter_id = 1;

INSERT INTO problem_statistics (problem_id, submitted_user_count, correct_user_count)
SELECT
    p.id,
    0,
    0
FROM problems p
WHERE p.chapter_id = 1;

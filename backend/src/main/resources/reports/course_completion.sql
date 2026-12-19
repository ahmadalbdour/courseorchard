-- Fan-out: 6 enrollment rows x 4 attempt rows = 24 joined rows, so every count was multiplied.
-- Fix: aggregate each table on its own, then join one row per course.
WITH e AS (
    SELECT course_id,
           COUNT(*)                    AS enrolled,
           SUM(status = 'COMPLETED')   AS completed
    FROM enrollments
    WHERE status <> 'CANCELLED'
    GROUP BY course_id
), qa AS (
    SELECT q.course_id,
           AVG(100 * a.score / a.max_score) AS avg_quiz_percent
    FROM quizzes q
    JOIN quiz_attempts a ON a.quiz_id = q.id
    GROUP BY q.course_id
)
SELECT c.title,
       COALESCE(e.enrolled, 0)                                        AS enrolled,
       COALESCE(e.completed, 0)                                       AS completed,
       COALESCE(ROUND(100 * e.completed / e.enrolled, 1), 0)          AS completion_rate,
       ROUND(qa.avg_quiz_percent, 1)                                  AS avg_quiz_percent
FROM courses c
LEFT JOIN e  ON e.course_id  = c.id
LEFT JOIN qa ON qa.course_id = c.id
WHERE c.status = 'PUBLISHED'
ORDER BY completion_rate DESC, c.title;

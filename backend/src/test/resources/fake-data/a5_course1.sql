-- FAKE data for a local database only (A5). Never real student data.
INSERT INTO users (full_name, email, role, created_at) VALUES
  ('Test Student One',   'student1@example.com', 'STUDENT', NOW(6)),
  ('Test Student Two',   'student2@example.com', 'STUDENT', NOW(6)),
  ('Test Student Three', 'student3@example.com', 'STUDENT', NOW(6)),
  ('Test Student Four',  'student4@example.com', 'STUDENT', NOW(6));
SET @s1 = (SELECT id FROM users WHERE email = 'student1@example.com');
SET @s2 = (SELECT id FROM users WHERE email = 'student2@example.com');
SET @s3 = (SELECT id FROM users WHERE email = 'student3@example.com');
SET @s4 = (SELECT id FROM users WHERE email = 'student4@example.com');
INSERT INTO enrollments (student_id, course_id, status, created_at, completed_at) VALUES
  (@s1, 1, 'COMPLETED', NOW(6), NOW(6)),
  (@s2, 1, 'COMPLETED', NOW(6), NOW(6)),
  (@s3, 1, 'COMPLETED', NOW(6), NOW(6)),
  (@s4, 1, 'CANCELLED', NOW(6), NULL);
INSERT INTO quiz_attempts (quiz_id, student_id, score, max_score, passed, created_at) VALUES
  (1, @s1, 4, 4, TRUE,  NOW(6)),
  (1, @s2, 3, 4, TRUE,  NOW(6)),
  (1, @s3, 1, 4, FALSE, NOW(6));

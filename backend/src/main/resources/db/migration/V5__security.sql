-- CourseOrchard schema, part 5 (Chapter 10): passwords. Never the password itself: only its BCrypt hash.
-- NULL for users created before v2.5; they cannot log in until a password is set.
ALTER TABLE users ADD COLUMN password_hash VARCHAR(100) NULL;

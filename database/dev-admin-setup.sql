USE lms_security_db;

-- ADMIN test account
UPDATE users
SET role = 'ADMIN',
    enabled = TRUE,
    account_locked = FALSE,
    failed_login_attempts = 0,
    lock_time = NULL
WHERE email = 'student1@example.com';

-- STUDENT test account
UPDATE users
SET role = 'STUDENT',
    enabled = TRUE,
    account_locked = FALSE,
    failed_login_attempts = 0,
    lock_time = NULL
WHERE email = 'student2@example.com';

-- INSTRUCTOR test account
UPDATE users
SET role = 'INSTRUCTOR',
    enabled = TRUE,
    account_locked = FALSE,
    failed_login_attempts = 0,
    lock_time = NULL
WHERE email = 'locktest@example.com';

-- Verify all test accounts
SELECT id, name, email, role, enabled, account_locked
FROM users
ORDER BY id;
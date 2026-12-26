-- Demo data for local runs. Password for every account below: Demo@123
-- Hash: BCrypt, cost 10. Regenerate with any BCryptPasswordEncoder if you change it.
USE smartuni;

INSERT INTO roles (name, description) VALUES
  ('ADMIN',    'Administrator'),
  ('LECTURER', 'Lecturer'),
  ('STUDENT',  'Student')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO users
  (email, password, last_name, first_name, full_name, phone, address, gender,
   role_id, is_email_verified, account_status, created_at, updated_at)
VALUES
  ('admin@smartuni.edu.vn',    '$2b$10$aQttw2eJMO9rE.xeRVP01OHpnO0VkBiTd8LkcjZXmhccS5iTpH2ne',
   'Demo', 'Admin', 'Demo Admin', '0900000001', 'Hanoi', 'Other',
   (SELECT id FROM roles WHERE name = 'ADMIN'), 1, 'ACTIVE', NOW(), NOW()),
  ('lecturer@smartuni.edu.vn', '$2b$10$aQttw2eJMO9rE.xeRVP01OHpnO0VkBiTd8LkcjZXmhccS5iTpH2ne',
   'Demo', 'Lecturer', 'Demo Lecturer', '0900000002', 'Hanoi', 'Other',
   (SELECT id FROM roles WHERE name = 'LECTURER'), 1, 'ACTIVE', NOW(), NOW()),
  ('student@smartuni.edu.vn',  '$2b$10$aQttw2eJMO9rE.xeRVP01OHpnO0VkBiTd8LkcjZXmhccS5iTpH2ne',
   'Demo', 'Student', 'Demo Student', '0900000003', 'Hanoi', 'Other',
   (SELECT id FROM roles WHERE name = 'STUDENT'), 1, 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE
  password = VALUES(password),
  role_id = VALUES(role_id),
  account_status = 'ACTIVE';

INSERT INTO student_profiles
  (user_id, student_code, enrollment_year, current_gpa, current_gpa_10,
   total_credits_earned, status, created_at, updated_at)
SELECT id, 'SV2026001', 2023, 3.42, 8.60, 96, 'STUDYING', NOW(), NOW()
FROM users WHERE email = 'student@smartuni.edu.vn'
ON DUPLICATE KEY UPDATE student_code = VALUES(student_code);

INSERT INTO lecturer_profiles
  (user_id, lecturer_code, specialization, degree, academic_rank, status, created_at, updated_at)
SELECT id, 'GV2026001', 'Software Engineering', 'PhD', 'Lecturer', 'WORKING', NOW(), NOW()
FROM users WHERE email = 'lecturer@smartuni.edu.vn'
ON DUPLICATE KEY UPDATE lecturer_code = VALUES(lecturer_code);

-- ============================================================================
-- Seed / sample data for the Employee Leave and Attendance Administration System
-- Run after schema.sql (or after the Spring Boot app has created the tables).
-- ============================================================================

USE leave_attendance_db;

-- Departments
INSERT INTO department (department_code, department_name, location, active) VALUES
 ('HR',   'Human Resources', 'Bengaluru', 1),
 ('ENG',  'Engineering',     'Pune',      1),
 ('FIN',  'Finance',         'Mumbai',    1),
 ('SALE', 'Sales',           'Delhi',     1);

-- Leave types
INSERT INTO leave_type (leave_type_code, leave_type_name, max_days_allowed, active) VALUES
 ('CL', 'Casual Leave',  12, 1),
 ('SL', 'Sick Leave',    10, 1),
 ('EL', 'Earned Leave',  18, 1),
 ('ML', 'Maternity Leave', 90, 1);

-- Employees
INSERT INTO employee (employee_code, first_name, last_name, email, designation, date_of_joining, department_id, active) VALUES
 ('EMP001', 'Ananya', 'Sharma', 'ananya.sharma@example.com', 'HR Manager',        '2021-03-01', 1, 1),
 ('EMP002', 'Rohan',  'Verma',  'rohan.verma@example.com',   'Software Engineer', '2022-06-15', 2, 1),
 ('EMP003', 'Priya',  'Nair',   'priya.nair@example.com',    'Senior Developer',  '2020-01-10', 2, 1),
 ('EMP004', 'Karan',  'Mehta',  'karan.mehta@example.com',   'Accountant',        '2023-02-20', 3, 1),
 ('EMP005', 'Sneha',  'Iyer',   'sneha.iyer@example.com',    'Sales Executive',   '2022-11-05', 4, 1);

-- Leave requests
INSERT INTO leave_request (employee_id, leave_type_id, start_date, end_date, reason, status, applied_date, remarks, approved_by, number_of_days) VALUES
 (2, 1, '2026-12-10', '2026-12-11', 'Personal work',        'PENDING',  '2026-12-02', NULL,                 NULL,        2),
 (3, 2, '2026-11-20', '2026-11-20', 'Fever',                'APPROVED', '2026-11-18', 'Approved by manager', 'Ananya Sharma', 1),
 (4, 3, '2026-12-20', '2026-12-24', 'Family function',      'PENDING',  '2026-12-01', NULL,                 NULL,        5),
 (5, 1, '2026-11-05', '2026-11-05', 'Personal errand',      'REJECTED', '2026-11-03', 'Insufficient notice', 'Ananya Sharma', 1);

-- Attendance (sample history)
INSERT INTO attendance (employee_id, attendance_date, status, check_in_time, check_out_time, remarks) VALUES
 (2, '2026-12-01', 'PRESENT', '09:05:00', '18:02:00', NULL),
 (3, '2026-12-01', 'PRESENT', '09:00:00', '18:10:00', NULL),
 (4, '2026-12-01', 'HALF_DAY', '09:10:00', '13:30:00', 'Left early - personal'),
 (5, '2026-12-01', 'ABSENT',  NULL,        NULL,        'No show, no prior notice'),
 (3, '2026-11-20', 'ON_LEAVE', NULL,       NULL,        'Sick leave approved');

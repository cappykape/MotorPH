-- ==================================================
-- 📍 04.) Database Validation & Test Queries
-- ==================================================

USE WWW_MotorPH_DB;

-- ==================================================
-- 📍 4.1.) Record Count Validation
-- ==================================================

SELECT COUNT(*) AS departments
FROM T_Departments;

SELECT COUNT(*) AS positions
FROM T_Positions;

SELECT COUNT(*) AS employees
FROM T_Employees;

SELECT COUNT(*) AS employee_positions
FROM T_Employee_Positions;

SELECT COUNT(*) AS employee_compensation
FROM T_Employee_Compensation;

SELECT COUNT(*) AS users
FROM T_Users;

SELECT COUNT(*) AS attendance_records
FROM T_Attendance;

-- ==================================================
-- 📍 4.2.) Employee Master Data
-- ==================================================

SELECT
employee_number,
first_name,
last_name,
employment_status
FROM T_Employees
ORDER BY employee_number;

-- ==================================================
-- 📍 4.3.) Employee + Position + Department
-- ==================================================

SELECT
e.employee_number,
CONCAT(e.first_name, ' ', e.last_name) AS employee_name,
p.job_title,
d.department_name
FROM T_Employees e
INNER JOIN T_Employee_Positions ep
ON e.employee_number = ep.employee_number
INNER JOIN T_Positions p
ON ep.position_id = p.position_id
INNER JOIN T_Departments d
ON p.department_id = d.department_id
ORDER BY e.employee_number;

-- ==================================================
-- 📍 4.4.) Employee Compensation
-- ==================================================

SELECT
e.employee_number,
CONCAT(e.first_name, ' ', e.last_name) AS employee_name,
c.basic_salary,
c.rice_subsidy,
c.phone_allowance,
c.clothing_allowance
FROM T_Employees e
INNER JOIN T_Employee_Compensation c
ON e.employee_number = c.employee_number
ORDER BY e.employee_number;

-- ==================================================
-- 📍 4.5.) User Accounts
-- ==================================================

SELECT
u.employee_number,
u.username,
u.role,
u.enabled
FROM T_Users u
ORDER BY u.employee_number;

-- ==================================================
-- 📍 4.6.) Supervisor Relationships
-- ==================================================

SELECT
e.employee_number,
CONCAT(e.first_name, ' ', e.last_name) AS employee_name,
s.employee_number AS supervisor_number,
CONCAT(s.first_name, ' ', s.last_name) AS supervisor_name
FROM T_Employees e
LEFT JOIN T_Employees s
ON e.supervisor_employee_number = s.employee_number
ORDER BY e.employee_number;

-- ==================================================
-- 📍 4.7.) Attendance Records
-- ==================================================

SELECT
employee_number,
attendance_date,
time_in,
time_out
FROM T_Attendance
ORDER BY attendance_date DESC
LIMIT 20;

-- ==================================================
-- 📍 4.8.) Employees Per Department
-- ==================================================

SELECT
d.department_name,
COUNT(*) AS employee_count
FROM T_Departments d
INNER JOIN T_Positions p
ON d.department_id = p.department_id
INNER JOIN T_Employee_Positions ep
ON p.position_id = ep.position_id
GROUP BY d.department_name
ORDER BY employee_count DESC;

-- ==================================================
-- 📍 4.9.) Highest Paid Employees
-- ==================================================

SELECT
e.employee_number,
CONCAT(e.first_name, ' ', e.last_name) AS employee_name,
c.basic_salary
FROM T_Employees e
INNER JOIN T_Employee_Compensation c
ON e.employee_number = c.employee_number
ORDER BY c.basic_salary DESC
LIMIT 10;

-- ==================================================
-- 📍 4.10.) Enabled User Accounts
-- ==================================================

SELECT
username,
role
FROM T_Users
WHERE enabled = TRUE;

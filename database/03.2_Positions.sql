-- ==================================================
-- 📍 03.2.) Seed Data - T_Positions
-- ==================================================

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Chief Executive Officer',
department_id
FROM T_Departments
WHERE department_name = 'Admin';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Accounting Head',
department_id
FROM T_Departments
WHERE department_name = 'Finance';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Chief Finance Officer',
department_id
FROM T_Departments
WHERE department_name = 'Finance';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Payroll Manager',
department_id
FROM T_Departments
WHERE department_name = 'Finance';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Payroll Rank and File',
department_id
FROM T_Departments
WHERE department_name = 'Finance';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Payroll Team Leader',
department_id
FROM T_Departments
WHERE department_name = 'Finance';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'HR Manager',
department_id
FROM T_Departments
WHERE department_name = 'HR';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'HR Rank and File',
department_id
FROM T_Departments
WHERE department_name = 'HR';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'HR Team Leader',
department_id
FROM T_Departments
WHERE department_name = 'HR';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'IT Operations and Systems',
department_id
FROM T_Departments
WHERE department_name = 'IT';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Chief Marketing Officer',
department_id
FROM T_Departments
WHERE department_name = 'MKT';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Sales & Marketing',
department_id
FROM T_Departments
WHERE department_name = 'MKT';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Account Manager',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Account Rank and File',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Account Team Leader',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Chief Operating Officer',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Customer Service and Relations',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

INSERT INTO T_Positions (
job_title,
department_id
)
SELECT
'Supply Chain and Logistics',
department_id
FROM T_Departments
WHERE department_name = 'Operations';

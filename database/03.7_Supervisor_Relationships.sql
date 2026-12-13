-- ==================================================
-- 📍 03.7.) Seed Data - Supervisor Relationships
-- ==================================================

UPDATE T_Employees
SET supervisor_employee_number = 10001
WHERE employee_number IN (
10002,
10003,
10004
);

UPDATE T_Employees
SET supervisor_employee_number = 10002
WHERE employee_number IN (
10005,
10006,
10015
);

UPDATE T_Employees
SET supervisor_employee_number = 10006
WHERE employee_number = 10007;

UPDATE T_Employees
SET supervisor_employee_number = 10007
WHERE employee_number IN (
10008,
10009
);

UPDATE T_Employees
SET supervisor_employee_number = 10003
WHERE employee_number = 10010;

UPDATE T_Employees
SET supervisor_employee_number = 10010
WHERE employee_number = 10011;

UPDATE T_Employees
SET supervisor_employee_number = 10011
WHERE employee_number IN (
10012,
10013,
10014
);

UPDATE T_Employees
SET supervisor_employee_number = 10015
WHERE employee_number IN (
10016,
10017
);

UPDATE T_Employees
SET supervisor_employee_number = 10016
WHERE employee_number IN (
10018,
10019,
10020,
10021,
10022,
10023,
10024
);

UPDATE T_Employees
SET supervisor_employee_number = 10017
WHERE employee_number IN (
10025,
10026,
10027,
10028,
10029,
10030,
10031
);

UPDATE T_Employees
SET supervisor_employee_number = 10004
WHERE employee_number IN (
10032,
10033,
10034
);

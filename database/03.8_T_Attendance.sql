-- ==================================================
-- 📍 03.8.) Seed Data - T_Attendance
-- ==================================================
-----------------------------------------------------

## -- ATTENDANCE DATA IMPORT NOTES

-- Due to MySQL Workbench and MySQL Server security
-- restrictions regarding LOAD DATA LOCAL INFILE,
-- attendance records are imported using the
-- Table Data Import Wizard.
----------------------------

-- Source File:
-- attendance.csv
-----------------

## -- Import Procedure:


-- 1. Right-click T_Attendance
-- 2. Select "Table Data Import Wizard"
-- 3. Select attendance.csv
-- 4. Import into a temporary table
--    named attendance_import
-- 5. Execute the SQL below
---------------------------

-- Expected Record Count:
-- 5168 rows
------------

-- ==================================================

INSERT INTO T_Attendance (
employee_number,
attendance_date,
time_in,
time_out,
status
)
SELECT
`Employee #`,
STR_TO_DATE(`Date`, '%m/%d/%Y'),
STR_TO_DATE(`Log In`, '%H:%i'),
STR_TO_DATE(`Log Out`, '%H:%i'),
NULL
FROM attendance_import;

-- ==================================================
-- Validation
-- ==================================================

SELECT COUNT(*)
FROM T_Attendance;


SELECT * FROM T_Requests;

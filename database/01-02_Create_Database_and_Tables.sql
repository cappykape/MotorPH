-- ==================================================
-- 📍 0.) Database Creation
-- ==================================================

CREATE DATABASE IF NOT EXISTS WWW_MotorPH_DB;
USE WWW_MotorPH_DB;


-- ==================================================
-- 📍 1.) T_Departments
-- ==================================================

CREATE TABLE T_Departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE
);


-- ==================================================
-- 📍 2.) T_Positions
-- ==================================================

CREATE TABLE T_Positions (
    position_id INT AUTO_INCREMENT PRIMARY KEY,
    job_title VARCHAR(100) NOT NULL,
    department_id INT NOT NULL,
    CONSTRAINT uq_t_positions_title_department
        UNIQUE (job_title, department_id),
    CONSTRAINT fk_t_positions_department
        FOREIGN KEY (department_id)
        REFERENCES T_Departments(department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);


-- ==================================================
-- 📍 3.) T_Employees
-- ==================================================

CREATE TABLE T_Employees (
    employee_number INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birthday DATE NOT NULL,
    employment_status VARCHAR(50) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    sss_number VARCHAR(20) NOT NULL UNIQUE,
    philhealth_number VARCHAR(20) NOT NULL UNIQUE,
    tin_number VARCHAR(20) NOT NULL UNIQUE,
    pagibig_number VARCHAR(20) NOT NULL UNIQUE,
    supervisor_employee_number INT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_t_employees_supervisor
        FOREIGN KEY (supervisor_employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

ALTER TABLE T_Employees AUTO_INCREMENT = 10001;


-- ==================================================
-- 📍 4.) T_Employee_Positions
-- ==================================================

CREATE TABLE T_Employee_Positions (
    employee_number INT PRIMARY KEY,
    position_id INT NOT NULL,
    CONSTRAINT fk_t_employee_positions_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_t_employee_positions_position
        FOREIGN KEY (position_id)
        REFERENCES T_Positions(position_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);


-- ==================================================
-- 📍 5.) T_Employee_Compensation
-- ==================================================

CREATE TABLE T_Employee_Compensation (
    employee_number INT PRIMARY KEY,
    basic_salary DECIMAL(12,2) NOT NULL,
    rice_subsidy DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    phone_allowance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    clothing_allowance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_t_basic_salary_nonnegative
        CHECK (basic_salary >= 0),
    CONSTRAINT chk_t_rice_subsidy_nonnegative
        CHECK (rice_subsidy >= 0),
    CONSTRAINT chk_t_phone_allowance_nonnegative
        CHECK (phone_allowance >= 0),
    CONSTRAINT chk_t_clothing_allowance_nonnegative
        CHECK (clothing_allowance >= 0),
    CONSTRAINT fk_t_employee_compensation_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);


-- ==================================================
-- 📍 6.) T_Users
-- ==================================================

CREATE TABLE T_Users (
    employee_number INT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_t_users_role
        CHECK (role IN ('ADMIN', 'FINANCE', 'HR', 'MKT', 'OPERATIONS', 'IT')),
    CONSTRAINT fk_t_users_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);


-- ==================================================
-- 📍 7.) T_Attendance
-- ==================================================

CREATE TABLE T_Attendance (
    attendance_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_number INT NOT NULL,
    attendance_date DATE NOT NULL,
    time_in TIME NOT NULL,
    time_out TIME NULL,
    status VARCHAR(30) NULL,
    CONSTRAINT uq_t_attendance_session
        UNIQUE (employee_number, attendance_date, time_in),
    CONSTRAINT fk_t_attendance_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);


-- ==================================================
-- 📍 8.) T_Requests
-- ==================================================

CREATE TABLE T_Requests (
    request_id VARCHAR(20) PRIMARY KEY,
    employee_number INT NOT NULL,
    request_type VARCHAR(30) NOT NULL,
    category VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    start_time TIME NULL,
    end_time TIME NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL,
    date_filed DATE NOT NULL,
    approved_by_employee_number INT NULL,
    CONSTRAINT chk_t_requests_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_t_requests_date_range
        CHECK (end_date >= start_date),
    CONSTRAINT fk_t_requests_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_t_requests_approver
        FOREIGN KEY (approved_by_employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);


-- ==================================================
-- 📍 9.) T_Payroll_Records
-- ==================================================

CREATE TABLE T_Payroll_Records (
    payroll_record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_number INT NULL,  
    payroll_year INT NOT NULL,
    payroll_month INT NOT NULL,
    basic_salary DECIMAL(12,2) NULL,  
    rice_subsidy DECIMAL(12,2) NULL,
    phone_allowance DECIMAL(12,2) NULL,
    clothing_allowance DECIMAL(12,2) NULL,
    gross_pay DECIMAL(12,2) NULL,
    sss DECIMAL(12,2) NULL,
    philhealth DECIMAL(12,2) NULL,
    pagibig DECIMAL(12,2) NULL,
    withholding_tax DECIMAL(12,2) NULL,
    total_deductions DECIMAL(12,2) NULL,
    net_pay DECIMAL(12,2) NULL,
    record_type VARCHAR(20) NOT NULL DEFAULT 'PAYSLIP',  -- ← NEW! PAYSLIP or SUMMARY
    processed_by_employee_number INT NULL,
    processed_at DATETIME NOT NULL,
    pdf_path VARCHAR(255) NULL,
    
    -- Unique constraint: one payslip per employee per period, summary per period
    CONSTRAINT uq_t_payroll_record 
        UNIQUE (employee_number, payroll_year, payroll_month, record_type),
    
    CONSTRAINT chk_t_payroll_month
        CHECK (payroll_month BETWEEN 1 AND 12),
        
    CONSTRAINT chk_t_payroll_record_type
        CHECK (record_type IN ('PAYSLIP', 'SUMMARY')),
        
    CONSTRAINT fk_t_payroll_employee
        FOREIGN KEY (employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
        
    CONSTRAINT fk_t_payroll_processed_by
        FOREIGN KEY (processed_by_employee_number)
        REFERENCES T_Employees(employee_number)
        ON UPDATE CASCADE
        ON DELETE SET NULL
       ); 
-- ==================================================
-- 📍 10.) T_Holidays
-- ==================================================

    CREATE TABLE T_Holidays (
    holiday_id INT AUTO_INCREMENT PRIMARY KEY,
    holiday_date DATE NOT NULL,
    holiday_name VARCHAR(100) NOT NULL,
    holiday_type ENUM('REGULAR', 'SPECIAL_NON_WORKING') NOT NULL,
    is_movable BOOLEAN DEFAULT FALSE,
    UNIQUE KEY uq_holiday_date (holiday_date)

);
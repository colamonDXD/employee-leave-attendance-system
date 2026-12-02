-- ============================================================================
-- Employee Leave and Attendance Administration System
-- MySQL schema (run manually for reference; Spring Boot/Hibernate also
-- auto-creates/updates these tables on startup via spring.jpa.hibernate.ddl-auto=update)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS leave_attendance_db CHARACTER SET utf8mb4;
USE leave_attendance_db;

-- ----------------------------------------------------------------------------
-- 1. department  (master)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS department (
    department_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_code VARCHAR(20)  NOT NULL,
    department_name VARCHAR(100) NOT NULL,
    location        VARCHAR(100),
    active           TINYINT(1)  NOT NULL DEFAULT 1,
    CONSTRAINT uk_department_code UNIQUE (department_code)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. employee  (master; many employees -> one department)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employee (
    employee_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code   VARCHAR(20)  NOT NULL,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL,
    designation     VARCHAR(50),
    date_of_joining DATE         NOT NULL,
    department_id   BIGINT       NOT NULL,
    active          TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT uk_employee_code UNIQUE (employee_code),
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id)
        REFERENCES department (department_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. leave_type  (master)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS leave_type (
    leave_type_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    leave_type_code  VARCHAR(20) NOT NULL,
    leave_type_name  VARCHAR(50) NOT NULL,
    max_days_allowed INT         NOT NULL,
    active           TINYINT(1)  NOT NULL DEFAULT 1,
    CONSTRAINT uk_leave_type_code UNIQUE (leave_type_code)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. leave_request  (transaction; many -> employee, many -> leave_type)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS leave_request (
    leave_request_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id      BIGINT       NOT NULL,
    leave_type_id    BIGINT       NOT NULL,
    start_date       DATE         NOT NULL,
    end_date         DATE         NOT NULL,
    reason           VARCHAR(255) NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    applied_date     DATE         NOT NULL,
    remarks          VARCHAR(255),
    approved_by      VARCHAR(50),
    number_of_days   INT          NOT NULL,
    CONSTRAINT fk_leave_request_employee FOREIGN KEY (employee_id)
        REFERENCES employee (employee_id),
    CONSTRAINT fk_leave_request_leave_type FOREIGN KEY (leave_type_id)
        REFERENCES leave_type (leave_type_id),
    CONSTRAINT chk_leave_status CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. attendance  (transaction; many -> employee; one row per employee per day)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id      BIGINT      NOT NULL,
    attendance_date  DATE        NOT NULL,
    status           VARCHAR(20) NOT NULL,
    check_in_time    TIME,
    check_out_time   TIME,
    remarks          VARCHAR(255),
    CONSTRAINT uk_employee_date UNIQUE (employee_id, attendance_date),
    CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id)
        REFERENCES employee (employee_id),
    CONSTRAINT chk_attendance_status CHECK (status IN ('PRESENT','ABSENT','HALF_DAY','ON_LEAVE'))
) ENGINE=InnoDB;

-- ============================================================================
-- Entity-Relationship summary
-- ============================================================================
-- department (1) ----< employee (many)
-- employee   (1) ----< leave_request (many)
-- leave_type (1) ----< leave_request (many)
-- employee   (1) ----< attendance (many)   [unique per employee_id + attendance_date]
-- ============================================================================

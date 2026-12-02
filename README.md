# Employee Leave and Attendance Administration System

**Domain:** Human Resources
**Stack:** Angular (frontend) + Spring Boot / Java (backend REST API) + MySQL (database)

A working, end-to-end HR operations app: department & employee master data, leave-type
configuration, leave request workflow (apply → approve/reject/cancel), and daily
attendance entry/correction, with a dashboard summary.

---

## 1. Project layout

```
AA/
├── backend/              Spring Boot REST API (Java 21, Maven)
├── frontend/             Angular 18 app (standalone components)
├── database/
│   ├── schema.sql        Table DDL (also auto-applied by Hibernate on boot)
│   └── seed.sql          Sample data matching the screenshots/demo below
├── postman/
│   └── Leave-Attendance-System.postman_collection.json
└── README.md             (this file)
```

## 2. Architecture / tech mapping

| Layer | Technology |
|---|---|
| Frontend | Angular 18 (standalone components, Reactive Forms, `HttpClient` services, Router), Bootstrap 5 for layout/styling |
| API | Spring Boot 3.3 REST controllers, `@Valid` bean validation, centralized `@RestControllerAdvice` error handling |
| Backend services | Spring `@Service` classes encapsulating business rules (see §5) |
| Persistence | Spring Data JPA / Hibernate, MySQL 8.4 |
| Testing tool | Postman collection in `postman/` |

No mock data is used in the frontend — every page talks to the real Spring Boot API,
which persists to real MySQL tables.

## 3. Entities / ER model (5 tables)

```
Department (1) ────< Employee (many)
Employee   (1) ────< LeaveRequest (many)
LeaveType  (1) ────< LeaveRequest (many)
Employee   (1) ────< Attendance (many)      [UNIQUE (employee_id, attendance_date)]
```

- **Department** — `department_code` (unique), `department_name`, `location`, `active`
- **Employee** — `employee_code` (unique), `first_name`, `last_name`, `email` (unique),
  `designation`, `date_of_joining`, `department_id` (FK), `active`
- **LeaveType** — `leave_type_code` (unique), `leave_type_name`, `max_days_allowed`, `active`
- **LeaveRequest** — `employee_id` (FK), `leave_type_id` (FK), `start_date`, `end_date`,
  `reason`, `status` (PENDING/APPROVED/REJECTED/CANCELLED), `applied_date`, `remarks`,
  `approved_by`, `number_of_days`
- **Attendance** — `employee_id` (FK), `attendance_date`, `status`
  (PRESENT/ABSENT/HALF_DAY/ON_LEAVE), `check_in_time`, `check_out_time`, `remarks`

Full DDL with constraints: [`database/schema.sql`](database/schema.sql).

## 4. REST API

Base URL: `http://localhost:8080/api`

| Resource | Endpoints |
|---|---|
| Departments | `GET/POST /departments`, `GET/PUT/DELETE /departments/{id}`, `PATCH /departments/{id}/deactivate` |
| Leave Types | `GET/POST /leave-types`, `GET/PUT /leave-types/{id}`, `PATCH /leave-types/{id}/deactivate` |
| Employees | `GET/POST /employees` (`?departmentId=`), `GET/PUT/DELETE /employees/{id}`, `PATCH /employees/{id}/deactivate` |
| Leave Requests | `GET/POST /leave-requests` (`?employeeId=&status=`), `GET/PUT/DELETE /leave-requests/{id}`, `PATCH /leave-requests/{id}/status` |
| Attendance | `GET/POST /attendance` (`?employeeId=&date=&from=&to=`), `GET/PUT/DELETE /attendance/{id}` |
| Dashboard | `GET /dashboard/summary` |

Errors are returned as consistent JSON:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "...", "path": "...", "fieldErrors": { "email": "..." } }
```
Import [`postman/Leave-Attendance-System.postman_collection.json`](postman/Leave-Attendance-System.postman_collection.json)
into Postman to exercise every endpoint, including the validation/business-rule
failure cases (invalid email, duplicate attendance, overlapping leave).

## 5. Business rules implemented

- **Validation**: required fields, email format, string lengths, positive numbers,
  date-of-joining not in the future — enforced with Jakarta Bean Validation
  (`@NotBlank`, `@Email`, `@Size`, `@Min`, `@PastOrPresent`) and returned as HTTP 400
  with field-level messages.
- **Duplicate prevention**: unique `department_code`, `employee_code`, `email`,
  `leave_type_code`; a DB-level unique constraint plus an application check stop two
  attendance rows for the same employee on the same date.
- **Leave request workflow**: new requests start `PENDING`. Allowed transitions are
  `PENDING → APPROVED/REJECTED/CANCELLED` and `APPROVED → CANCELLED`; any other
  transition is rejected (400). Editing is only allowed while `PENDING`.
- **Overlap check**: a new/updated leave request that overlaps another
  PENDING/APPROVED request for the same employee is rejected.
- **Yearly cap**: approving a leave request that would push the employee's approved
  days for that leave type past `max_days_allowed` for the year is rejected.
- **Safe deletes**: Employees/Departments with existing leave or attendance history
  cannot be hard-deleted (use **Deactivate** instead) — this is exactly the
  "do not delete employees with approved/pending leave history" rule from the brief.
  Leave requests that are `APPROVED`/`REJECTED` cannot be deleted (cancel instead).

## 6. Running it locally

### Prerequisites
- Java 21 JDK
- MySQL 8.x reachable at `localhost:3306`
- Node.js 18+ / npm, Angular CLI (`npm i -g @angular/cli`)
- Maven (or use the Maven Wrapper if you add one)

### 6.1 Database
```powershell
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS leave_attendance_db CHARACTER SET utf8mb4; CREATE USER IF NOT EXISTS 'leaveapp'@'localhost' IDENTIFIED BY 'LeaveApp123!'; GRANT ALL PRIVILEGES ON leave_attendance_db.* TO 'leaveapp'@'localhost';"
mysql -u leaveapp -pLeaveApp123! leave_attendance_db < database/schema.sql
mysql -u leaveapp -pLeaveApp123! leave_attendance_db < database/seed.sql
```
(Credentials match `backend/src/main/resources/application.properties` — change both
if you use different ones.)

### 6.2 Backend
```powershell
cd backend
mvn spring-boot:run
```
Starts on `http://localhost:8080`. Hibernate also auto-creates/updates the schema on
boot (`spring.jpa.hibernate.ddl-auto=update`), so `schema.sql` is for reference/manual
setup, not strictly required.

> **Windows note:** this project configures Tomcat's **NIO2** connector
> (`Http11Nio2Protocol`) in `LeaveAttendanceApplication`. On some locked-down Windows
> setups the default NIO connector fails to start with
> `IOException: Unable to establish loopback connection` because its internal
> `Selector` self-pipe relies on a loopback Unix-domain socket that gets blocked.
> NIO2 uses Windows I/O Completion Ports instead and avoids the problem — no action
> needed, it's already configured.

### 6.3 Frontend
```powershell
cd frontend
npm install
ng serve --port 4200
```
Open `http://localhost:4200`. CORS on the backend allows any `http://localhost:*`
origin in dev, so the UI works regardless of which port `ng serve` picks.

## 7. Manual test checklist

| Test | Steps | Expected |
|---|---|---|
| Create/Read | Add a department, employee, leave type | New record appears in list immediately |
| Update | Edit an existing record | Updated values persist after refresh |
| Duplicate leave | Apply for overlapping dates for the same employee | Rejected with a clear error |
| Invalid input | Submit employee with a malformed email | Form shows validation error, no request sent |
| Business rule | Mark attendance twice for the same employee/date | Second attempt rejected (400) |
| Delete/Deactivate | Deactivate a department vs. delete an employee with leave history | Deactivate succeeds; hard delete is blocked with a message |

## 8. Screenshots to capture for submission

1. **Project setup** — this repo's folder structure + `backend/pom.xml` / `frontend/angular.json`.
2. **Dashboard** — `http://localhost:4200/dashboard` showing live counts.
3. **Create** — the "Add Employee" (or any master) form with data entered, before Save.
4. **Read/List** — the Employees or Leave Requests table with multiple rows.
5. **Update** — editing a record and the updated row afterward.
6. **Delete/Status change** — deactivating a department, or approving/rejecting a leave request.
7. **API via Postman** — a request/response pair for one `POST` and one validation-failure case.
8. **Database** — `SHOW TABLES;` and a `SELECT * FROM employee;` in the MySQL client, plus the FK list from `schema.sql`.

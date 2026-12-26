# Student Management System – Spring Boot REST API + PostgreSQL + Angular

A full-stack **Student Management System** (Assignment 3) built with **Angular**, **Spring Boot 4.0.11**, **Spring Data JPA**, and **PostgreSQL**. The Angular frontend communicates with the Spring Boot REST API over HTTP/JSON, and all student records are persisted in a PostgreSQL database.

---

## Project Description

This project completes the three-part Student Management System assignment by integrating the existing Angular frontend (Assignment 1) with a layered Spring Boot REST API backend (Assignment 3) backed by PostgreSQL.

### Key Features
- **Dashboard**: Shows Total Students, Total Courses, and Recently Added Student.
- **Add Student**: Create a student record with real-time client-side and server-side validation.
- **View Students**: Load and display all student records stored in PostgreSQL.
- **Edit Student**: Open an edit modal pre-filled with existing values and save changes to PostgreSQL.
- **Delete Student**: Delete a record with a confirmation dialog.
- **Search Students**: Filter students by full name, email, or course.
- **Error Handling & Feedback**: Loading states, success banners, empty-state messages, and user-friendly server error messages (duplicate email, validation errors, missing student ID, server unavailable).
- **CORS Protection**: Configured to allow requests from the Angular development origin (`http://localhost:4200`).

---

## Technologies Used

| Layer | Technology |
| --- | --- |
| Frontend | Angular 22.3, TypeScript, HTML5, CSS3, RxJS, HttpClient |
| Backend | Java 21 (bytecode target), Spring Boot 4.0.11, Spring Web MVC, Spring Data JPA, Jakarta Bean Validation |
| Database | PostgreSQL |
| Build Tools | Maven Wrapper (`mvnw`), npm, Angular CLI |
| Testing | JUnit 5, Mockito, Spring Boot MockMvc, Vitest, Angular Testing |
| API Testing | Postman |

---

## Architecture Diagram

```mermaid
flowchart TD
    UI["Angular Frontend\n(http://localhost:4200)"] -->|"HTTP / JSON\n(HttpClient + Observables)"| CORS["CorsConfig\n(Allows localhost:4200)"]
    CORS --> CTRL["StudentController\n(@RestController /api/students)"]
    CTRL --> SVC["StudentService\n(Business Logic & Validation)"]
    SVC --> REPO["StudentRepository\n(JpaRepository<Student, Long>)"]
    REPO --> DB[("PostgreSQL\nDatabase: student_management\nTable: student")]
    CTRL -.->|"Exceptions"| ERR["GlobalExceptionHandler\n(@RestControllerAdvice)"]
```

---

## Project Folder Structure

```text
project1/
├── README.md
├── .gitignore
├── frontend/
│   └── student-management-ui/
│       ├── package.json
│       └── src/
│           └── app/
│               ├── app.config.ts            # Configures provideHttpClient() & router
│               ├── app.routes.ts
│               ├── app.ts / app.html / app.css
│               ├── models/
│               │   └── student.ts           # Student & StudentPayload interfaces
│               ├── services/
│               │   └── student.ts           # StudentService (HttpClient CRUD)
│               └── components/
│                   ├── student-form/        # Add student form + validation
│                   └── student-list/        # Dashboard, search, table, edit & delete modals
│
└── backend/
    └── student-management-backend/
        ├── pom.xml
        ├── mvnw / mvnw.cmd
        └── src/
            ├── main/
            │   ├── java/com/example/student_management_backend/
            │   │   ├── StudentManagementBackendApplication.java
            │   │   ├── config/
            │   │   │   └── CorsConfig.java
            │   │   ├── controller/
            │   │   │   └── StudentController.java
            │   │   ├── entity/
            │   │   │   └── Student.java
            │   │   ├── exception/
            │   │   │   ├── DuplicateEmailException.java
            │   │   │   ├── ErrorResponse.java
            │   │   │   ├── GlobalExceptionHandler.java
            │   │   │   └── ResourceNotFoundException.java
            │   │   ├── repository/
            │   │   │   └── StudentRepository.java
            │   │   └── service/
            │   │       └── StudentService.java
            │   └── resources/
            │       └── application.properties
            └── test/
                └── java/com/example/student_management_backend/
                    ├── StudentManagementBackendApplicationTests.java
                    ├── controller/StudentControllerTest.java
                    └── service/StudentServiceTest.java
```

---

## Prerequisites

- **Java 21** (or newer JDK compatible with Spring Boot 4.0.11 and `--release 21`)
- **PostgreSQL** (running on `localhost:5432`) and pgAdmin or `psql`
- **Node.js & npm** (compatible with Angular 22)
- **Postman** (optional, for manual API testing)

---

## PostgreSQL Database Setup

1. Start PostgreSQL and open **pgAdmin** or **psql**.
2. Create the database:
   ```sql
   CREATE DATABASE student_management;
   ```
3. You do **not** need to create the `student` table manually — Hibernate generates it automatically on startup (`spring.jpa.hibernate.ddl-auto=update`) with the following schema:
   | Column | Type | Constraint |
   | --- | --- | --- |
   | `id` | `BIGINT` | Primary Key, auto-generated (`IDENTITY`) |
   | `full_name` | `VARCHAR(100)` | `NOT NULL` |
   | `email` | `VARCHAR(150)` | `NOT NULL`, `UNIQUE` |
   | `course` | `VARCHAR(100)` | `NOT NULL` |
   | `age` | `INTEGER` | `NOT NULL` (validated between `16` and `100`) |

---

## Backend Configuration

File: `backend/student-management-backend/src/main/resources/application.properties`

```properties
spring.application.name=student-management-backend

server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/student_management
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false
```

> **Security Note:** Never hardcode real database credentials in `application.properties` or commit passwords to GitHub. Always provide `DB_USERNAME` and `DB_PASSWORD` via environment variables (or Eclipse Run Configuration → Environment).

---

## How to Run the Spring Boot Backend

### Using PowerShell
```powershell
cd backend\student-management-backend
$env:DB_USERNAME = "YOUR_DB_USERNAME"
$env:DB_PASSWORD = "YOUR_DB_PASSWORD"
.\mvnw.cmd spring-boot:run
```

If you have multiple JDKs installed, point `JAVA_HOME` to Java 21 (or newer compatible JDK) in the same terminal session before running `mvnw.cmd`.

### Using Eclipse
1. Import `backend/student-management-backend` as an **Existing Maven Project**.
2. Open **Run → Run Configurations → Spring Boot App / Java Application → Environment**.
3. Add `DB_USERNAME` and `DB_PASSWORD`.
4. Run `StudentManagementBackendApplication`.

Backend URL: `http://localhost:8080`

---

## How to Run the Angular Frontend

```powershell
cd frontend\student-management-ui
npm install
npm start
```

Frontend URL: `http://localhost:4200`

---

## REST API Endpoint Documentation

Base URL: `http://localhost:8080/api/students`

| Method | Endpoint | Purpose | Success Status | Error Statuses |
| --- | --- | --- | --- | --- |
| `POST` | `/api/students` | Create a new student | `201 Created` | `400 Bad Request`, `409 Conflict` (duplicate email) |
| `GET` | `/api/students` | Get all students | `200 OK` | `503 Service Unavailable` |
| `GET` | `/api/students/{id}` | Get student by ID | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `PUT` | `/api/students/{id}` | Update student details | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/students/{id}` | Delete student by ID | `204 No Content` | `400 Bad Request`, `404 Not Found` |

### Sample JSON Request (`POST` / `PUT`)

```json
{
  "fullName": "Rahul Sharma",
  "email": "rahul@example.com",
  "course": "Java",
  "age": 22
}
```

### Sample Error Response (`400 Bad Request`)

```json
{
  "timestamp": "2026-12-26T20:10:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Please enter a valid email.",
  "errors": {
    "email": "Please enter a valid email."
  }
}
```

### Sample Error Response (`404 Not Found`)

```json
{
  "timestamp": "2026-12-26T20:10:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 99"
}
```

---

## Testing Instructions

### Automated Backend Tests (Unit & MockMvc)
```powershell
cd backend\student-management-backend
.\mvnw.cmd test "-Dtest=StudentServiceTest,StudentControllerTest"
```
To also run the full `@SpringBootTest` context load test, ensure PostgreSQL is running and `DB_USERNAME` / `DB_PASSWORD` are set, then run:
```powershell
.\mvnw.cmd test
```

### Automated Frontend Build & Unit Tests
```powershell
cd frontend\student-management-ui
npm run build
npx ng test --watch=false
```

### Manual Postman Verification Checklist
1. `POST http://localhost:8080/api/students` with the sample JSON → expect `201 Created`.
2. `GET http://localhost:8080/api/students` → expect `200 OK` with JSON array.
3. `GET http://localhost:8080/api/students/1` → expect `200 OK`.
4. `PUT http://localhost:8080/api/students/1` with updated JSON → expect `200 OK`.
5. `POST` again with the same email → expect `409 Conflict` (`Email already exists.`).
6. `POST` with `age: 12` → expect `400 Bad Request` (`Age must be within the allowed range (16 to 100).`).
7. `GET http://localhost:8080/api/students/999` → expect `404 Not Found`.
8. Restart Spring Boot and run `GET http://localhost:8080/api/students` → verify records persisted in PostgreSQL.
9. `DELETE http://localhost:8080/api/students/1` → expect `204 No Content`.

---

## Screenshots

Add screenshots here before final submission:
- `Angular Dashboard & Student List`
- `Add Student Form (with validation)`
- `Edit & Delete Confirmation Modals`
- `Postman API Test Results (POST / GET / PUT / DELETE)`
- `pgAdmin / PostgreSQL student Table Records`

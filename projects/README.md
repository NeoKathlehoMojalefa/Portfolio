# Full Stack Portfolio Projects

Three complete full stack web applications built with Java Spring Boot, MySQL, HTML, CSS, and JavaScript.

---

## Projects

### 1. Student Portal Web App  (`student-portal/`)
A web app for managing course enrollments, grades, timetables, and announcements.
- **Backend:** Java 17, Spring Boot 3, Spring Security, JPA + MySQL
- **Frontend:** HTML, CSS, JavaScript (single file, no build tool)
- **Port:** 8080

### 2. E-Commerce REST API  (`ecommerce/`)
A full e-commerce platform with product listings, cart, orders, and JWT auth.
- **Backend:** Java 17, Spring Boot 3, Spring Security, JPA + MySQL
- **Frontend:** HTML, CSS, JavaScript
- **Port:** 8081

### 3. Internship Tracker  (`internship-tracker/`)
Track internship applications — status, deadlines, contacts, notes.
- **Backend:** Java 17, Spring Boot 3, Spring Security, JPA + MySQL
- **Frontend:** HTML, CSS, JavaScript
- **Port:** 8082

---

## Skills Demonstrated Across All Projects

| Skill | Where |
|---|---|
| **Java** | Spring Boot backend, OOP models, services, controllers |
| **HTML** | Frontend structure for all 3 apps |
| **CSS** | Custom styling, responsive layout, dark/light themes |
| **JavaScript** | Vanilla JS, fetch API, DOM manipulation, JWT handling |
| **SQL** | MySQL schemas, normalisation, foreign keys, seed data |
| **OOP** | Encapsulation, inheritance via JPA, service abstraction |
| **Debugging** | Proper exception handling, meaningful error messages |
| **Testing** | JUnit 5 + Mockito unit tests per project |
| **Software Design** | MVC pattern, layered architecture, DTO separation |
| **Git** | .gitignore configured for each project |
| **VS Code** | `.vscode/settings.json` in each project |
| **IntelliJ IDEA** | Standard Maven structure, ready to import |
| **MySQL** | Primary database for all 3 |

---

## How to Run Each Project

### Prerequisites
- Java 17+ (`java -version`)
- Maven (`mvn -version`)
- MySQL 8 running locally

### Steps (same for all 3)
```bash
# 1. Import the database
mysql -u root -p < sql/schema.sql

# 2. Update the password in:
#    backend/src/main/resources/application.properties

# 3. Run the backend
cd backend
mvn spring-boot:run

# 4. Open the frontend — no server needed
open frontend/index.html
```

### Run tests
```bash
cd backend
mvn test
```

---

## Test Credentials

| Project | Email | Password | Role |
|---|---|---|---|
| Student Portal | student@portal.com | student123 | Student |
| Student Portal | admin@portal.com | admin123 | Admin |
| E-Commerce | user@shop.com | user123 | User |
| E-Commerce | admin@shop.com | admin123 | Admin |
| Internship Tracker | alex@email.com | student123 | User |

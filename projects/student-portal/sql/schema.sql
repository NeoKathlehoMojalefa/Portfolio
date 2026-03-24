-- ============================================================
-- Student Portal Web App — MySQL Schema
-- Run: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_portal_db;
USE student_portal_db;

-- Users (students + admins)
CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        ENUM('STUDENT','ADMIN') DEFAULT 'STUDENT',
    student_no  VARCHAR(20) UNIQUE,
    programme   VARCHAR(150) DEFAULT '',
    year        INT DEFAULT 1,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Courses / Modules
CREATE TABLE courses (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(20) NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    description TEXT,
    credits     INT NOT NULL,
    department  VARCHAR(100) NOT NULL,
    lecturer    VARCHAR(100) DEFAULT '',
    capacity    INT DEFAULT 50,
    semester    VARCHAR(30) DEFAULT 'Semester 1',
    year        INT DEFAULT 1,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Enrollments
CREATE TABLE enrollments (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL,
    status      ENUM('ACTIVE','DROPPED','COMPLETED') DEFAULT 'ACTIVE',
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(id) ON DELETE CASCADE,
    UNIQUE KEY uq_enroll (student_id, course_id)
);

-- Grades
CREATE TABLE grades (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL,
    marks       INT NOT NULL CHECK (marks BETWEEN 0 AND 100),
    grade       CHAR(1),
    type        ENUM('EXAM','TEST','ASSIGNMENT','PROJECT') DEFAULT 'EXAM',
    semester    VARCHAR(30) DEFAULT 'Semester 1',
    year        INT DEFAULT 2025,
    feedback    TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(id) ON DELETE CASCADE
);

-- Timetable
CREATE TABLE timetable (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id   BIGINT NOT NULL,
    day         ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY') NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    venue       VARCHAR(100) DEFAULT '',
    type        ENUM('LECTURE','TUTORIAL','PRACTICAL','LAB') DEFAULT 'LECTURE',
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- Announcements
CREATE TABLE announcements (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    body        TEXT NOT NULL,
    author_id   BIGINT NOT NULL,
    priority    ENUM('LOW','NORMAL','HIGH','URGENT') DEFAULT 'NORMAL',
    course_id   BIGINT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id)  REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(id) ON DELETE SET NULL
);

-- ============================================================
-- Seed Data
-- ============================================================
-- Passwords: BCrypt hash of 'admin123' and 'student123'
INSERT INTO users (name, email, password, role, student_no, programme, year) VALUES
('Admin User',  'admin@portal.com',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'ADMIN',   NULL,       NULL,                           NULL),
('Thabo Nkosi', 'student@portal.com', '$2a$10$8K1p/a0dR6xxC/zNzKxGIeOlQBJkFmb3IazL8XqV0Q0AeHjGgVaRi', 'STUDENT', 'STU00001', 'BSc Information Technology',   2);

INSERT INTO courses (code, name, description, credits, department, lecturer, semester, year) VALUES
('ITK201','Data Structures & Algorithms','Arrays, linked lists, trees, graphs and algorithm complexity.',16,'Computer Science','Dr. Molefe','Semester 1',2),
('ITK202','Database Management Systems','SQL, normalisation, relational and NoSQL databases.',16,'Computer Science','Prof. Van der Berg','Semester 1',2),
('ITK203','Web Development','HTML, CSS, JavaScript, React and Node.js full stack.',16,'Computer Science','Ms. Dlamini','Semester 1',2),
('ITK204','Operating Systems','Process management, memory, file systems and concurrency.',12,'Computer Science','Dr. Sithole','Semester 2',2),
('ITK205','Software Engineering','SDLC, design patterns and agile methodologies.',16,'Computer Science','Prof. Adams','Semester 2',2),
('MAT201','Discrete Mathematics','Logic, sets, graph theory and proof techniques.',12,'Mathematics','Dr. Khumalo','Semester 1',2),
('COM201','Technical Communication','Professional writing and documentation.',8,'Communication','Ms. Botha','Semester 1',2),
('NET201','Computer Networks','TCP/IP, routing, switching and network security.',12,'Computer Science','Mr. Mahlangu','Semester 2',2);

INSERT INTO enrollments (student_id, course_id) VALUES (2,1),(2,2),(2,3),(2,4),(2,5);

INSERT INTO grades (student_id, course_id, marks, grade, type, semester, year, feedback) VALUES
(2,1,78,'B','EXAM','Semester 1',2025,'Good understanding of tree structures.'),
(2,1,82,'A','ASSIGNMENT','Semester 1',2025,'Excellent sorting algorithm implementation.'),
(2,2,65,'B','EXAM','Semester 1',2025,'Improve normalisation techniques.'),
(2,2,70,'B','TEST','Semester 1',2025,'Good SQL queries.'),
(2,3,88,'A','EXAM','Semester 1',2025,'Outstanding project.'),
(2,3,91,'A','PROJECT','Semester 1',2025,'Excellent full stack implementation.'),
(2,4,55,'C','TEST','Semester 2',2025,'Review process scheduling.'),
(2,5,73,'B','ASSIGNMENT','Semester 2',2025,'Good understanding of agile.');

INSERT INTO timetable (course_id, day, start_time, end_time, venue, type) VALUES
(1,'MONDAY','08:00','10:00','Lab A101','LECTURE'),
(2,'MONDAY','11:00','13:00','Room B204','LECTURE'),
(3,'TUESDAY','08:00','10:00','Lab C301','PRACTICAL'),
(1,'TUESDAY','14:00','16:00','Lab A101','TUTORIAL'),
(4,'WEDNESDAY','09:00','11:00','Room D102','LECTURE'),
(5,'WEDNESDAY','13:00','15:00','Room B204','LECTURE'),
(2,'THURSDAY','10:00','12:00','Lab A202','LAB'),
(3,'THURSDAY','14:00','16:00','Lab C301','TUTORIAL'),
(5,'FRIDAY','08:00','10:00','Room B204','TUTORIAL'),
(4,'FRIDAY','11:00','13:00','Room D102','PRACTICAL');

INSERT INTO announcements (title, body, author_id, priority) VALUES
('Welcome to Semester 1, 2025!','Welcome back students! Please complete your registrations and ensure fees are up to date.',1,'HIGH'),
('Library Extended Hours','The library will be open 07:00-22:00 during the exam period.',1,'NORMAL'),
('Campus Wi-Fi Maintenance','Wi-Fi will be down Saturday 02:00-06:00. Plan accordingly.',1,'LOW');

INSERT INTO announcements (title, body, author_id, priority, course_id) VALUES
('ITK203 Project Deadline','Web Development project due Friday 14 March at 23:59. Late submissions -10% per day.',1,'URGENT',3),
('ITK201 Test 1 Results','Data Structures Test 1 results are now available. Contact Dr. Molefe for queries.',1,'NORMAL',1);

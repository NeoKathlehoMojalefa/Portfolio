-- ============================================================
-- Internship Tracker — MySQL Schema
-- Run: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS internship_db;
USE internship_db;

CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE internships (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    company      VARCHAR(200) NOT NULL,
    role         VARCHAR(200) NOT NULL,
    date_applied DATE NOT NULL,
    deadline     DATE,
    status       ENUM('APPLIED','INTERVIEW','OFFER','REJECTED','WITHDRAWN') DEFAULT 'APPLIED',
    location     VARCHAR(150) DEFAULT '',
    salary       VARCHAR(100) DEFAULT '',
    notes        TEXT,
    job_url      VARCHAR(500) DEFAULT '',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE contacts (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    internship_id BIGINT NOT NULL,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) DEFAULT '',
    phone         VARCHAR(50)  DEFAULT '',
    role          VARCHAR(100) DEFAULT '',
    notes         TEXT,
    FOREIGN KEY (internship_id) REFERENCES internships(id) ON DELETE CASCADE
);

-- ============================================================
-- Seed Data
-- ============================================================
INSERT INTO users (name, email, password) VALUES
('Alex Johnson', 'alex@email.com', '$2a$10$8K1p/a0dR6xxC/zNzKxGIeOlQBJkFmb3IazL8XqV0Q0AeHjGgVaRi');

INSERT INTO internships (user_id, company, role, date_applied, deadline, status, location, notes) VALUES
(1, 'Stripe',   'Backend Engineering Intern',     DATE_SUB(CURDATE(),INTERVAL 20 DAY), DATE_ADD(CURDATE(),INTERVAL 3  DAY), 'INTERVIEW', 'Remote',          'Technical screen scheduled'),
(1, 'Figma',    'Product Design Intern',          DATE_SUB(CURDATE(),INTERVAL 15 DAY), DATE_ADD(CURDATE(),INTERVAL 12 DAY), 'APPLIED',   'San Francisco, CA','Portfolio submitted'),
(1, 'Notion',   'Software Engineering Intern',    DATE_SUB(CURDATE(),INTERVAL 30 DAY), DATE_SUB(CURDATE(),INTERVAL 5  DAY), 'REJECTED',  'Remote',          'No feedback provided'),
(1, 'Vercel',   'Frontend Intern',                DATE_SUB(CURDATE(),INTERVAL 10 DAY), DATE_ADD(CURDATE(),INTERVAL 25 DAY), 'APPLIED',   'Remote',          'Alumni referral'),
(1, 'Linear',   'Full Stack Intern',              DATE_SUB(CURDATE(),INTERVAL 5  DAY), DATE_ADD(CURDATE(),INTERVAL 40 DAY), 'APPLIED',   'Remote',          ''),
(1, 'Shopify',  'Data Engineering Intern',        DATE_SUB(CURDATE(),INTERVAL 8  DAY), DATE_ADD(CURDATE(),INTERVAL 7  DAY), 'INTERVIEW', 'Toronto, Canada',  'Second round interview');

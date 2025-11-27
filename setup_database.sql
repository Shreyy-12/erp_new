-- ==========================================
-- UNIVERSITY ERP - MASTER SEED SCRIPT
-- ==========================================

-- 1. SETUP AUTHENTICATION DATABASE
CREATE DATABASE IF NOT EXISTS auth_db;
USE auth_db;

DROP TABLE IF EXISTS user_auth;
CREATE TABLE user_auth (
  user_id int NOT NULL AUTO_INCREMENT,
  username varchar(50) NOT NULL,
  role varchar(20) NOT NULL,
  password_hash varchar(255) NOT NULL,
  status varchar(20) DEFAULT 'Active',
  failed_attempts int DEFAULT 0,
  last_login timestamp NULL DEFAULT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY username (username)
);

-- ==========================================
-- SEED DATA: USERS
-- Password for ALL accounts is: admin123
-- Hash: $2a$10$wlwmTNJ5.So7FPT5yU4GcuXCP6hYCgB60dcku.Cz0xC2t7WfNx1iu
-- ==========================================

-- 1. Admin (ID 1)
INSERT INTO user_auth (username, role, password_hash) VALUES
('admin1', 'Admin', '$2a$10$wlwmTNJ5.So7FPT5yU4GcuXCP6hYCgB60dcku.Cz0xC2t7WfNx1iu');

-- 2. Instructor (ID 2)
INSERT INTO user_auth (username, role, password_hash) VALUES
('inst1', 'Instructor', '$2a$10$wlwmTNJ5.So7FPT5yU4GcuXCP6hYCgB60dcku.Cz0xC2t7WfNx1iu');

-- 3. Student 1 (ID 3)
INSERT INTO user_auth (username, role, password_hash) VALUES
('stu1', 'Student', '$2a$10$wlwmTNJ5.So7FPT5yU4GcuXCP6hYCgB60dcku.Cz0xC2t7WfNx1iu');

-- 4. Student 2 (ID 4)
INSERT INTO user_auth (username, role, password_hash) VALUES
('stu2', 'Student', '$2a$10$wlwmTNJ5.So7FPT5yU4GcuXCP6hYCgB60dcku.Cz0xC2t7WfNx1iu');


-- 2. SETUP ERP DATABASE
CREATE DATABASE IF NOT EXISTS erp_db;
USE erp_db;

-- Table: Courses
DROP TABLE IF EXISTS courses;
CREATE TABLE courses (
  course_id int NOT NULL AUTO_INCREMENT,
  code varchar(20) NOT NULL,
  title varchar(100) NOT NULL,
  credits int DEFAULT NULL,
  PRIMARY KEY (course_id),
  UNIQUE KEY code (code)
);

-- Table: Instructors
DROP TABLE IF EXISTS instructors;
CREATE TABLE instructors (
  user_id int NOT NULL,
  department varchar(50) DEFAULT NULL,
  name varchar(100) NOT NULL,
  PRIMARY KEY (user_id)
);

-- Table: Students
DROP TABLE IF EXISTS students;
CREATE TABLE students (
  user_id int NOT NULL,
  roll_no varchar(50) NOT NULL,
  name varchar(100) DEFAULT NULL,
  program varchar(100) DEFAULT NULL,
  year int DEFAULT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY roll_no (roll_no)
);

-- Table: Sections
DROP TABLE IF EXISTS sections;
CREATE TABLE sections (
  section_id int NOT NULL AUTO_INCREMENT,
  course_id int DEFAULT NULL,
  instructor_id int DEFAULT NULL,
  day_time varchar(100) DEFAULT NULL,
  room varchar(50) DEFAULT NULL,
  capacity int DEFAULT NULL,
  semester varchar(50) DEFAULT NULL,
  year int DEFAULT NULL,
  weight_mid double DEFAULT 0.3,
  weight_end double DEFAULT 0.5,
  weight_quiz double DEFAULT 0.2,
  PRIMARY KEY (section_id),
  FOREIGN KEY (course_id) REFERENCES courses (course_id)
);

-- Table: Enrollments
DROP TABLE IF EXISTS enrollments;
CREATE TABLE enrollments (
  enrollment_id int NOT NULL AUTO_INCREMENT,
  student_id int DEFAULT NULL,
  section_id int DEFAULT NULL,
  status varchar(20) DEFAULT 'Enrolled',
  drop_deadline date DEFAULT NULL,
  PRIMARY KEY (enrollment_id),
  FOREIGN KEY (section_id) REFERENCES sections (section_id),
  UNIQUE KEY unique_enrollment (student_id, section_id)
);

-- Table: Marks
DROP TABLE IF EXISTS marks;
CREATE TABLE marks (
  marks_id int NOT NULL AUTO_INCREMENT,
  student_id int DEFAULT NULL,
  section_id int DEFAULT NULL,
  mid_sem int DEFAULT 0,
  end_sem int DEFAULT 0,
  quiz int DEFAULT 0,
  final_score double DEFAULT 0,
  letter_grade varchar(5) DEFAULT NULL,
  PRIMARY KEY (marks_id),
  UNIQUE KEY unique_mark (student_id, section_id)
);

-- Table: Settings
DROP TABLE IF EXISTS settings;
CREATE TABLE settings (
  setting_key varchar(50) NOT NULL,
  setting_value varchar(100) DEFAULT NULL,
  PRIMARY KEY (setting_key)
);

-- ==========================================
-- SEED DATA: ERP PROFILES
-- ==========================================

-- 1. Instructor Profile (Links to User ID 2)
INSERT INTO instructors (user_id, name, department) VALUES
(2, 'Dr. Inst One', 'Computer Science');

-- 2. Student Profiles (Links to User IDs 3 & 4)
INSERT INTO students (user_id, roll_no, name, program, year) VALUES
(3, '2025001', 'Student One', 'B.Tech', 1),
(4, '2025002', 'Student Two', 'B.Tech', 1);

-- 3. Default Settings
INSERT INTO settings VALUES ('maintenance_on', 'false');

-- 4. Optional: Sample Course & Section
INSERT INTO courses (code, title, credits) VALUES ('CS101', 'Intro to Java', 4);
INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, year) VALUES
(1, 2, 'Mon 10AM', 'C21', 60, 2025);
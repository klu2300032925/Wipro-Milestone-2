-- Run BEFORE starting the application (MySQL Workbench)
CREATE DATABASE IF NOT EXISTS studentdb;

-- Run AFTER adding students (verification)
USE studentdb;
SHOW TABLES;
SELECT * FROM student;

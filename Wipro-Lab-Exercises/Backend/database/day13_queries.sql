USE student_service_db;
SELECT * FROM student WHERE department = 'CSE';
SELECT department, COUNT(*) FROM student GROUP BY department;
SELECT name FROM student ORDER BY name;

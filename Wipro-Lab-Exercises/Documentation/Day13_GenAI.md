# Day-13 GenAI and Backend Evaluation (AI assisted: Claude)

## 1. REST API test cases
| Case | Request | Expected |
|---|---|---|
| Create student | POST /students with valid body | 201 |
| Get all | GET /students | 200 |
| Get existing | GET /students/1 | 200 |
| Get missing | GET /students/999 | 404 |
| Delete existing | DELETE /students/1 | 204 |

## 2. Spring Boot exception: "Port 8080 was already in use" (seen on this laptop)
Cause: another process was listening on 8080.
Steps: run `netstat -ano | findstr :8080`, identify the process, then stop it if safe or start with `--server.port=8090`.

## 3. SQL queries (logic checked in SQLite with sample data; run in MySQL too)
```
SELECT * FROM student WHERE department = 'CSE';
-> [(1, 'Asha', 'CSE', 'asha@example.com'), (3, 'Divya', 'CSE', 'divya@example.com')]
SELECT department, COUNT(*) FROM student GROUP BY department;
-> [('CSE', 2), ('ECE', 1)]
SELECT name FROM student ORDER BY name;
-> [('Asha',), ('Divya',), ('Ravi',)]
```

## 4. Review of StudentService
- Add input validation (@Valid, @NotBlank, @Email) in the microservice.
- Use request/response DTOs instead of exposing the entity.
- update() should keep fields that are not supplied.
- Kafka send failures are only logged; an outbox table would avoid lost events.

## 5. Mini project
Student, Course and Marks services, Eureka, Gateway, Resilience4J, Kafka, MySQL, Swagger, JUnit and Mockito:
see Backend/Day-09-to-13-Cloud. Submission also needs GitHub, Postman collection, database scripts and architecture diagram.

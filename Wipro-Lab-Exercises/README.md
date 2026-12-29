# Wipro Backend - Sections 1 to 6

STATUS: Code written but NOT compiled, run or tested yet. No screenshots captured.

## Setup (2 min)
Extract so that this folder is C:\WiproWorkspace\Wipro-Lab-Exercises (do not overwrite an existing one).

## Section 1: Spring REST (in-memory)
    cd C:\WiproWorkspace\Wipro-Lab-Exercises\Backend\Day-01-Spring-REST
    mvn spring-boot:run
Postman: POST, GET, GET /1, PUT /1, DELETE /1 on http://localhost:8080/students
(use requests 01-04 and 18 from the collection). Screenshot, then Ctrl+C.

## Sections 2-6: JPA, Advanced JPA, Exceptions, Testing, OpenAPI
One project that builds up across these sections.

    cd ..\Day-02-to-06-Student-Management
    mvn test
Command Prompt:  set DB_PASSWORD=your_mysql_password
PowerShell:      $env:DB_PASSWORD="your_mysql_password"
    mvn spring-boot:run

Import Backend\postman collection and run the requests in number order (on an empty database, so ids are 1).
Swagger UI: http://localhost:8080/swagger-ui/index.html
MySQL check: Backend\database\studentdb.sql

## Screenshots (save in Screenshots folder)
- Backend_Exercise_01.png : Section 1 CRUD in Postman
- Backend_Exercise_02.png : Section 2 Postman + SELECT * FROM student in Workbench
- Backend_Exercise_03.png : pagination/sorting and department/course responses
- Backend_Exercise_04.png : validation error and 404 responses
- Backend_Exercise_05.png : mvn test summary
- Backend_Exercise_06.png : Swagger UI

## Still pending
Backend: Microservices intro, split services, Eureka/OpenFeign, Gateway, Resilience4J, Kafka, GenAI, mini project.
Also: all React, TypeScript/Angular and Capstone exercises, and GitHub submission.

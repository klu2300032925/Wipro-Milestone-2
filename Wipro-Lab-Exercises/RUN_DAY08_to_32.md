# Day-08 to Day-32

## Status (be accurate when submitting)
- Java (Day 08-13): code only. NOT compiled or run.
- TypeScript: compiled and run by Claude.
- React, Angular: built and browser-checked by Claude with a temporary mock API (not the Spring Boot backend).
  Not every individual exercise was checked, and nothing is verified on this laptop yet.

Set DB_PASSWORD in every Java terminal:  set DB_PASSWORD=your_password

## Day 08 (Backend\Day-08-Microservices)
Run student, course, marks services (mvn spring-boot:run in each folder). Import the Day-08 Postman collection.

## Day 09-13 (Backend\Day-09-to-13-Cloud)   Stop Day-08 services first.
1. docker compose up -d          (Docker Desktop running; downloads Kafka)
2. Separate terminals, mvn spring-boot:run in: eureka-server, course-service, student-service, marks-service, api-gateway
3. Day 09: http://localhost:8761 screenshot; Feign requests from Postman
4. Day 10: requests through http://localhost:8085/api/...
5. Day 11: stop course-service, send "Feign: courses via student" 6 times (fallback).
   http://localhost:8081/actuator/health shows OPEN, after 10s HALF_OPEN. Start course-service again, send 2 times: CLOSED.
6. Day 12: create a student, screenshot logs of student and marks services, then GET marks.
7. Day 13: mvn test in the three services; Swagger http://localhost:8081/swagger-ui/index.html ; Documentation\Day13_GenAI.md

## Day 14-22 (React)
First run the Day-02 backend on 8081 (Day 22 needs it; stop the Day-09 student-service first).
    cd React\student-react-app
    npm install
    npm run dev           -> http://localhost:5173
Pages: Intro(14) Components(15) Props(16) Events(17, open F12) Forms(18) HOC(19) Login/Dashboard(20) Student, About(21) API(22)
Node server (Day 21):  cd React\node-server ; node server.js  -> http://localhost:3000/students

## Day 23 (TypeScript)
    cd TypeScript-Angular\typescript
    npm install -g typescript
    tsc index.ts --target es2022
    node index.js

## Day 24-32 (Angular), backend on 8081
    cd TypeScript-Angular\student-angular-app
    npm install -g @angular/cli@20
    npm install
    ng serve -o
Menu: home(24) binding(25) directives(26) parent, lifecycle(27-28) student(29) students, add-student(30-31) dashboard(32)

## Screenshots
Screenshots\Day-NN_a.png

## Git
.gitignore must contain target/ node_modules/ dist/ .angular/ .env

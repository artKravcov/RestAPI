# TestApp – Spring Boot Authentication Service

A simple authentication service built with **Spring Boot 3**, **Spring Security**, **JWT**, and **H2 Database**.  
---

##  Tech Stack
- **Java 21**
- **Spring Boot 3**
- **Spring Security**
- **JWT Authentication**
- **H2 Database** (in-memory)
- **Maven**
- **Docker / Docker Compose**

---

##  How to Run

>  Requirements: Only **Docker** and **Docker Compose** need to be installed.  
> No local Java or Maven setup required.

```bash
# Build and start the application
docker-compose up --build
```

Once started, the service will be available at:

```
http://localhost:8080
```

You can test endpoints such as:
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`

Example request:
```json
{
  "username": "testuser",
  "password": "password"
}
```

---

## Running Tests (Optional, Locally)
If you want to run the tests locally (outside Docker):

```bash
mvn clean test
```

You should see:
```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Endpoints Overview

| Method | Endpoint              | Description                |
|--------|------------------------|-----------------------------|
| POST   | `/api/auth/register`   | Register new user          |
| POST   | `/api/auth/login`      | Login with credentials     |
| POST   | `/api/auth/refresh`    | Refresh expired token      |

---

## Database
The application uses **H2 in-memory/file database** for simplicity.  
You can access the H2 console at:
```
http://localhost:8080/h2-console
```

Use these credentials:
```
JDBC URL: jdbc:h2:file:./data/testAoo
Username: sa
Password: password
```
If it does not work try:
JDBC URL: jdbc:h2:file:./data/testAoo
Username: sa
Password: 
---

## Docker Details

**Dockerfile:**
- Based on `eclipse-temurin:21-jdk-jammy`
- Copies the built JAR from `target/`
- Runs the app with `java -jar`

**docker-compose.yml:**
- Builds the app image  
- Maps port `8080:8080`  
- Uses volume for persistent H2 data (`./data:/app/data`)

---

Some specific moments may not work
For access to swagger go to: http://localhost:8080/swagger-ui/index.html or http://localhost:8080/swagger-ui/index.html#

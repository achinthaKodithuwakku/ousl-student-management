# Student Management System (REST API)

RESTful backend built with **Java 21**, **Spring Boot 4.1.1**, and **PostgreSQL** for the OUSL Cloud Computing Lab Assessment.

## Project Settings
- **Group:** `com.ousl.cloud`
- **Artifact:** `demo`
- **Package:** `com.ousl.cloud.demo`
- **Configuration:** `src/main/resources/application.yml`

## API Endpoints (`/api/students`)

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/students` | Create a student | `201 Created` |
| `GET` | `/api/students` | List all students | `200 OK` |
| `GET` | `/api/students/{id}` | Get student by ID | `200 OK` / `404` |
| `PUT` | `/api/students/{id}` | Update student by ID | `200 OK` / `404` |
| `DELETE` | `/api/students/{id}` | Delete student by ID | `204 No Content` / `404` |
| `GET` | `/actuator/health` | App & PostgreSQL health probe | `200 UP` / `503 DOWN` |

## Run Locally

1. Create a PostgreSQL database `ousl_cloud_db` (or run PostgreSQL in Docker):
   ```bash
   docker run -d --name postgres-db -p 5432:5432 \
     -e POSTGRES_DB=ousl_cloud_db -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=your-password \
     postgres:16-alpine
   ```
2. Set environment variables and run:
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/ousl_cloud_db"
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your-password"
   mvn spring-boot:run
   ```

## Docker (Local & AWS EC2 -> RDS)

```bash
docker build -t student-management .

# Run on EC2 connected to Amazon RDS PostgreSQL (TLS required)
docker run -d --name student-api -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://<rds-endpoint>:5432/ousl_cloud_db?sslmode=require" \
  -e DB_USERNAME="<db-user>" \
  -e DB_PASSWORD="<db-password>" \
  student-management
```

## Quick Test (cURL / Browser / Postman)

```bash
# Create
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Kamal Perera","email":"kamal@ousl.lk","course":"Cloud Computing"}'

# List all
curl http://localhost:8080/api/students

# Update
curl -X PUT http://localhost:8080/api/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Kamal Perera","email":"kamal.p@ousl.lk","course":"DevSecOps"}'

# Delete
curl -X DELETE http://localhost:8080/api/students/1

# Health check
curl http://localhost:8080/actuator/health
```

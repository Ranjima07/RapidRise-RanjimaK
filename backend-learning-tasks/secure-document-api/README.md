# Secure Document API

Secure Document API is a Spring Boot 3 backend service that provides:
- JWT authentication (register, login, refresh)
- Document CRUD operations with pagination
- File upload and download APIs with validation

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Security
- JWT (jjwt)
- Spring Data JPA
- PostgreSQL
- Maven
- springdoc-openapi (Swagger)

## Project Structure
```text
secure-document-api/
|-- pom.xml
|-- README.md
|-- .env
|-- uploads/
|-- src/main/java/com/example/securedocumentapi/
|   |-- controller/
|   |-- service/
|   |-- repository/
|   |-- model/
|   |-- security/
|   |-- config/
|   |-- exception/
|   `-- SecureDocumentApiApplication.java
`-- src/main/resources/application.properties
```

## Setup Instructions
1. Ensure Java 17, Maven, and PostgreSQL are installed.
2. Create PostgreSQL database:
   - `secure_docs`
3. Update `.env` if needed.
4. From project root, run:
   - `mvn spring-boot:run`

## Environment Variables
`.env`:
```env
DB_URL=jdbc:postgresql://localhost:5432/secure_docs
DB_USERNAME=postgres
DB_PASSWORD=password
JWT_SECRET=my_secret_key
JWT_EXPIRATION=3600000
```

## How To Run
```bash
mvn clean install
mvn spring-boot:run
```

Swagger UI:
- `http://localhost:8080/swagger-ui.html`

## Security
- Public endpoints:
  - `POST /auth/register`
  - `POST /auth/login`
- All other endpoints require:
  - `Authorization: Bearer <token>`

## Example API Endpoints
### Auth
- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`

### Document CRUD
- `POST /documents`
- `GET /documents?page=0&size=10&sortBy=createdAt&sortDir=desc`
- `GET /documents/{id}`
- `PUT /documents/{id}`
- `DELETE /documents/{id}`

### File APIs
- `POST /files/upload` (multipart/form-data, file field: `file`)
- `GET /files/{id}` (file metadata)
- `GET /files/{id}/link` (returns download URL)
- `GET /files/{id}/download`
- `PUT /files/{id}` (multipart/form-data, replace file and/or update metadata)
- `DELETE /files/{id}`

### File API Flow
1. Upload a file with `POST /files/upload`.
2. Read metadata with `GET /files/{id}`.
3. Generate a download link with `GET /files/{id}/link`.
4. Download the file with `GET /files/{id}/download`.
5. Replace or edit with `PUT /files/{id}`.
6. Remove file and metadata with `DELETE /files/{id}`.

## File Validation
- Allowed extensions: `pdf`, `png`, `jpg`
- Maximum file size: `5MB`
- Invalid files throw `InvalidFileException`

## Error Response Format
```json
{
  "timestamp": "2026-03-06T10:00:00",
  "status": 400,
  "message": "Invalid file type"
}
```

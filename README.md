# LMS Security Module

A secure backend application built using **Java, Spring Boot, Spring Security, JWT, and MySQL**. This project implements authentication, role-based access control, account protection, and secure REST APIs for a Learning Management System (LMS).

## Project Overview

The LMS Security Module provides a centralized security layer for managing users and controlling access to application resources.

It supports three user roles:

- **STUDENT** – Access authorized course resources.
- **INSTRUCTOR** – Access courses and create courses.
- **ADMIN** – Manage users, roles, account status, and locked accounts.

## Key Features

- User registration and login.
- JWT-based authentication.
- Access token and refresh token management.
- Refresh token rotation and revocation.
- Role-Based Access Control (RBAC).
- Password hashing using BCrypt.
- Account locking after five consecutive failed login attempts.
- Admin-controlled account unlocking.
- Enable and disable user accounts.
- Custom JSON responses for unauthorized and forbidden requests.
- Stateless Spring Security configuration.
- CORS configuration.
- Automated unit and integration tests.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL | Database |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| Maven | Dependency and build management |
| Postman | API testing |
| Swagger / OpenAPI | API documentation |

## User Roles and Permissions

| Operation | STUDENT | INSTRUCTOR | ADMIN |
|---|:---:|:---:|:---:|
| View courses | Yes | Yes | Yes |
| Create courses | No | Yes | Yes |
| Delete courses | No | No | Yes |
| Manage users | No | No | Yes |
| Update user roles | No | No | Yes |
| Unlock user accounts | No | No | Yes |

## API Reference

Base URL:

```text
http://localhost:8080
```

### 1. Authentication APIs

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register user | Not required |
| POST | `/api/auth/login` | Login and generate tokens | Not required |
| POST | `/api/auth/refresh` | Generate new tokens | Refresh token |
| POST | `/api/auth/logout` | Revoke refresh token | Refresh token |

### 2. Admin APIs

All endpoints require an ADMIN access token.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/users` | Retrieve all users |
| PUT | `/api/admin/users/{id}/role` | Update user role |
| PUT | `/api/admin/users/{id}/status` | Enable or disable account |
| PUT | `/api/admin/users/{id}/unlock` | Unlock account |

### 3. Course APIs

| Method | Endpoint | Required Role |
|---|---|---|
| GET | `/api/courses` | STUDENT, INSTRUCTOR, ADMIN |
| POST | `/api/courses` | INSTRUCTOR, ADMIN |
| DELETE | `/api/courses/{id}` | ADMIN |

### 4. User Profile API

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| GET | `/api/me` | Retrieve current authenticated user details | Access token |


### Authentication Header

For protected endpoints, use:

```http
Authorization: Bearer <ACCESS_TOKEN>
```

### HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 401 | Authentication required or invalid |
| 403 | Insufficient permissions |
| 400 | Invalid request data |

## Postman API Request Examples

All request bodies use JSON format with the following header:

```http
Content-Type: application/json
```

### Register User

**POST** `/api/auth/register`

```json
{
  "name": "Test Student",
  "email": "student@example.com",
  "password": "Student@123"
}
```

Expected status: `201 Created`

New registrations receive the STUDENT role by default.

### User Login

**POST** `/api/auth/login`

```json
{
  "email": "student@example.com",
  "password": "Student@123"
}
```

Expected status: `200 OK`

The response provides an access token and refresh token.

### Refresh Access Token

**POST** `/api/auth/refresh`

```json
{
  "refreshToken": "<REFRESH_TOKEN>"
}
```

Expected status: `200 OK`

A valid refresh token is used to generate new tokens.

### User Logout

**POST** `/api/auth/logout`

```json
{
  "refreshToken": "<REFRESH_TOKEN>"
}
```

Expected status: `200 OK`

The refresh token is revoked.

### Update User Role

**PUT** `/api/admin/users/{id}/role`

```json
{
  "role": "INSTRUCTOR"
}
```

Requires ADMIN authorization.

### Update User Account Status

**PUT** `/api/admin/users/{id}/status`

```json
{
  "enabled": false
}
```

Requires ADMIN authorization.

### Unlock User Account

**PUT** `/api/admin/users/{id}/unlock`

No request body is required.

Requires ADMIN authorization.

### Create Course

**POST** `/api/courses`

```json
{
  "title": "Java Programming",
  "description": "Learn Java fundamentals and OOP concepts."
}
```

Requires INSTRUCTOR or ADMIN authorization.

Expected status: `201 Created`

### Get All Courses

**GET** `/api/courses`

Requires authentication.

### Delete Course

**DELETE** `/api/courses/{id}`

Requires ADMIN authorization.

## Request Validation

| Field | Validation |
|---|---|
| Name | Cannot be blank |
| Email | Required and valid email format |
| Registration password | Minimum 8 characters |
| Login password | Cannot be blank |
| Role | Cannot be null |
| Enabled | Cannot be null |
| Course title | Required, maximum 150 characters |
| Course description | Maximum 1000 characters |


## Security Implementation

### JWT Authentication

- Access tokens are used to authenticate protected API requests.
- Refresh tokens are stored in the database using their SHA-256 hashes.
- Refresh token rotation is implemented.
- Revoked refresh tokens cannot be reused.
- Access tokens and refresh tokens have different token types and expiration periods.

### Password Security

Passwords are hashed using BCrypt before being stored in the database.

### Account Locking

After five consecutive failed login attempts, the user account is locked. An ADMIN can unlock the account through the admin API.

### Authorization

Spring Security uses URL-level authorization and method-level security to enforce role-based access restrictions.

## Automated Testing

The project includes automated unit and integration tests for authentication, account management, JWT validation, and access control.

**Latest verified test result:**

- Tests run: 15
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS

Run the test suite using:

```powershell
.\mvnw.cmd test
```

## Running the Project

### Prerequisites

- JDK 21 or a compatible newer JDK.
- MySQL Server 8.0 or later.
- Maven (or the included Maven Wrapper).
- IDE such as VS Code or Eclipse.

### Clone the Repository

```bash
git clone https://github.com/Tejas170704/lms-security-module.git
cd lms-security-module
```

### Configure Database

Create the MySQL database:

```sql
CREATE DATABASE lms_security_db;
```

Update the database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lms_security_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

Set the database password as an environment variable before starting the application.

### Configure JWT Secret

The application reads its JWT signing secret from the `JWT_SECRET` environment variable.

```properties
app.jwt.secret=${JWT_SECRET}
app.jwt.access-token-expiration=900000
app.jwt.refresh-token-expiration=604800000
```

The JWT secret must be a Base64-encoded key with sufficient length for the configured signing algorithm.

Never commit actual database passwords or JWT secrets to GitHub.

### Run Locally on Windows PowerShell

Set environment variables in the same PowerShell terminal:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```

If you already have a JWT secret configured, use that existing value:

```powershell
$env:JWT_SECRET = "your_existing_base64_secret"
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### Build the Project

```powershell
.\mvnw.cmd clean compile
```

### Run Tests

```powershell
.\mvnw.cmd test
```

### Start the Application

```powershell
.\mvnw.cmd spring-boot:run
```

The application currently runs locally at:

```text
http://localhost:8080
```

## API Testing

APIs can be tested using Postman or Swagger UI.

For protected endpoints, include the access token in the Authorization header:

```text
Authorization: Bearer <ACCESS_TOKEN>
```

## Future Enhancements

- HTTPS/TLS configuration.
- Password reset functionality.
- Audit logging.
- API rate limiting.
- Production deployment.

## Author

**Tejas Dhule**

Java Backend Developer | Spring Boot | Spring Security | JWT

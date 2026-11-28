# ResolveNow – Smart Complaint Management System

A microservices-based complaint management system that allows users to submit complaints, automatically assigns them to the appropriate support agents, tracks complaint status, and sends notifications.

## 📌 Project Overview

ResolveNow is designed to simplify complaint management through a distributed microservices architecture.

Users can register, log in, submit complaints, and track their complaint status. Administrators can manage complaints and assignments, while agents can view assigned complaints and update their progress.

The system uses JWT-based authentication and role-based authorization to secure its APIs.

## ✨ Features

- User registration and login.
- JWT-based authentication.
- Role-based access control (USER, AGENT, ADMIN).
- Complaint creation and tracking.
- Automatic complaint assignment based on keywords.
- Manual assignment management by administrators.
- Complaint status management.
- Notification management.
- Microservices communication using Eureka Service Discovery.
- Centralized API access through API Gateway.
- PostgreSQL database integration.

## 🏗️ System Architecture

The project consists of the following microservices:

| Service | Port | Responsibility |
|---|---:|---|
| Eureka Server | 8761 | Service discovery |
| API Gateway | 8000 | Centralized API routing |
| Auth Service | 8081 | Registration, login and JWT |
| Complaint Service | 8082 | Complaint management |
| Assignment Service | 8083 | Agent assignment management |
| Notification Service | 8084 | Notification management |

### Architecture Flow

```text
                 Client / Postman
                        |
                        |
                 API Gateway
                   Port 8000
                        |
             -----------------------
             |          |          |
             v          v          v
          Auth      Complaint   Assignment
         Service     Service     Service
          8081        8082        8083
                                   
                        |
                        v
                Notification Service
                       8084

                        |
                        v
                  Eureka Server
                     8761

                        |
                        v
                   PostgreSQL
                     5433
```

## 🛠️ Technologies Used

**Backend**
- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Cloud Gateway
- Netflix Eureka

**Database**
- PostgreSQL
- Hibernate ORM

**Authentication**
- JSON Web Token (JWT)
- Role-Based Access Control

**Development and Testing**
- Spring Tool Suite (STS)
- Maven
- Postman / REST Client
- Git and GitHub
- Docker

## 📂 Project Structure

```text
SOA-PROJECT/
│
├── api-gateway/
│
├── auth-service/
│
├── complaint-service/
│
├── assignment-service/
│
├── notification-service/
│
├── eureka-server/
│
├── database/
│
├── docker-compose.yml
│
├── resolvenow_backup.sql
├── resolvenow_db.dump
├── resolvenow_db.sql
│
└── README.md
```

## ⚙️ Installation and Setup

### 1. Prerequisites

Install the following:

- Java JDK 21
- Maven
- PostgreSQL
- Spring Tool Suite (STS) or IntelliJ IDEA
- Postman or REST Client
- Git

### 2. Clone the Repository

```bash
git clone https://github.com/Ganeshmamidala/SOA-PROJECT.git
```

Navigate into the project:

```bash
cd SOA-PROJECT
```

### 3. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE resolvenow_db;
```

Configure the database credentials in each microservice's `application.properties`.

Example for local development:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/resolvenow_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Make sure PostgreSQL is running and listening on port `5433`.

### 4. Configure Eureka Server

In the Eureka Server configuration:

```properties
spring.application.name=eureka-server
server.port=8761

eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

### 5. Configure API Gateway

Configure the Eureka URL:

```properties
spring.application.name=api-gateway
server.port=8000

eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.client.register-with-eureka=true
eureka.client.fetch-registry=true
```

### 6. Start the Microservices

Start the applications in the following order:

1. PostgreSQL Database
2. Eureka Server
3. Auth Service
4. Complaint Service
5. Assignment Service
6. Notification Service
7. API Gateway

Eureka Dashboard:

http://localhost:8761

API Gateway:

http://localhost:8000

> Note: The above localhost configuration is for running services directly on your computer. If using Docker Compose, configure service hostnames and ports according to the Docker network configuration.

## 🔐 Authentication

ResolveNow uses JWT authentication.

### Register a User

**POST** `/auth/register`

```json
{
  "username": "student1",
  "email": "student1@example.com",
  "password": "password123"
}
```

### Login

**POST** `/auth/login`

```json
{
  "username": "student1",
  "password": "password123"
}
```

After successful login, the server returns a JWT token.

Use this token for secured endpoints:

```http
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

### Pre-seeded Accounts

| Username | Password | Role |
|---|---|---|
| admin | password123 | ADMIN |
| ravi | password123 | AGENT |
| testuser | password123 | USER |

These accounts must be present in the configured database.

## 📡 API Endpoints

All API requests are routed through:

```text
http://localhost:8000
```

### 1. Authentication Service

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/auth/register` | Register a user | Public |
| POST | `/auth/login` | Login | Public |

### 2. Complaint Service

| Method | Endpoint | Description | Role |
|---|---|---|---|
| POST | `/complaints` | Create complaint | USER, ADMIN |
| GET | `/complaints` | Get all accessible complaints | All roles |
| GET | `/complaints/{id}` | Get complaint by ID | All roles |
| GET | `/complaints/user/{userId}` | Get complaints by user | USER, ADMIN |
| PUT | `/complaints/{id}/status?status=IN_PROGRESS` | Update complaint status | AGENT, ADMIN |
| DELETE | `/complaints/{id}` | Delete complaint | ADMIN |

### Create Complaint Example

**POST** `/complaints`

```json
{
  "description": "My internet and wifi are not working"
}
```

### Complaint Status Values

- CREATED
- ASSIGNED
- IN_PROGRESS
- RESOLVED
- CLOSED

### 3. Assignment Service

| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/assignments` | Get all accessible assignments | AGENT, ADMIN |
| GET | `/assignments/{id}` | Get assignment by ID | AGENT, ADMIN |
| GET | `/assignments/complaint/{complaintId}` | Get assignments by complaint | AGENT, ADMIN |
| GET | `/assignments/employee/{name}` | Get assignments by agent name | AGENT, ADMIN |
| GET | `/assignments/department/{department}` | Get assignments by department | ADMIN |
| POST | `/assignments` | Create manual assignment | ADMIN |
| DELETE | `/assignments/{id}` | Delete assignment | ADMIN |

### Manual Assignment Example

**POST** `/assignments`

```json
{
  "complaintId": 1,
  "userId": 1,
  "assignedTo": "Ravi",
  "department": "Network"
}
```

### 4. Notification Service

| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/notifications` | Get all accessible notifications | All roles |
| GET | `/notifications/{id}` | Get notification by ID | All roles |
| GET | `/notifications/user/{userId}` | Get notifications by user | USER, ADMIN |
| GET | `/notifications/complaint/{complaintId}` | Get notifications by complaint | USER, ADMIN |
| GET | `/notifications/status/{status}` | Filter by notification status | All roles |
| PUT | `/notifications/{id}/status?status=READ` | Update notification status | USER, ADMIN |
| POST | `/notifications` | Create manual notification | All roles |
| DELETE | `/notifications/{id}` | Delete notification | ADMIN |

### Create Notification Example

**POST** `/notifications`

```json
{
  "userId": 1,
  "complaintId": 1,
  "message": "Your complaint is being investigated.",
  "status": "UNREAD"
}
```

Notification status values:

- UNREAD
- READ

## 🤖 Automatic Complaint Assignment

ResolveNow supports keyword-based complaint routing.

When a user submits a complaint, the system uses its keyword routing rules to identify the appropriate support department and agent.

| Keywords | Assigned Agent | Department |
|---|---|---|
| Internet, WiFi | Ravi | Network |
| Payment, Refund | Priya | Finance |
| Login, Password | Arjun | IT Support |
| Other keywords | Rahul | General Support |

This helps route complaints to the appropriate support team.

## 👥 User Roles and Permissions

### USER
- Register and log in.
- Create complaints.
- View own complaints.
- View own notifications.
- Update own notification status.

### AGENT
- View assigned complaints.
- View own assignments.
- View notifications.
- Update assigned complaint status.

### ADMIN
- View all complaints.
- View all assignments.
- View all notifications.
- Delete complaints.
- Create and delete manual assignments.
- Manage notification records.

## 🧪 Testing

The APIs can be tested using Postman or REST Client.

Recommended testing workflow:

1. Register a new user.
2. Log in as USER.
3. Copy the JWT token.
4. Create a complaint.
5. Retrieve the complaint.
6. Check its automatic assignment.
7. Log in as ADMIN.
8. View all complaints and assignments.
9. Retrieve notifications.
10. Log in as AGENT.
11. Update the assigned complaint status.
12. Mark a notification as READ.

### Important Testing URLs

| Component | URL |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8000 |
| Auth Service | http://localhost:8081 |
| Complaint Service | http://localhost:8082 |
| Assignment Service | http://localhost:8083 |
| Notification Service | http://localhost:8084 |

## 🎯 Project Objectives

- Implement a microservices-based architecture.
- Develop independent services for different business responsibilities.
- Implement centralized API routing.
- Enable service discovery and registration.
- Secure APIs using JWT authentication.
- Implement role-based access control.
- Automate complaint assignment.
- Manage complaints, assignments, and notifications.

## 🚀 Future Enhancements

- Real-time notifications.
- Email and SMS alerts.
- Complaint priority management.
- Admin dashboard with analytics.
- Complaint resolution time tracking.
- Frontend web application.
- Improved monitoring and logging.

## 👨‍💻 Contributors

**Project:** ResolveNow – Smart Complaint Management System

**Repository:** [SOA-PROJECT](https://github.com/Ganeshmamidala/SOA-PROJECT)

---

⭐ If you find this project useful, consider giving the repository a star.


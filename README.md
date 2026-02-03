# Student Inventory System

A full-stack web application for managing student records, built with Angular for the frontend and Spring Boot microservices for the backend, using MySQL as the database.

## Project Structure

```
student-inventory-system/
├── backend/
│   └── student-service/          # Spring Boot microservice
│       ├── src/main/java/com/student/inventory/
│       │   ├── entity/           # JPA entities
│       │   ├── repository/       # Data repositories
│       │   ├── service/          # Business logic
│       │   ├── controller/       # REST controllers
│       │   └── config/           # Configuration classes
│       └── src/main/resources/
│           └── application.properties
└── frontend/                     # Angular application
    └── src/app/
        ├── components/           # Angular components
        ├── services/             # Angular services
        ├── models/               # TypeScript interfaces
        └── environments/         # Environment configurations
```

## Features

- Create, Read, Update, and Delete (CRUD) operations for students
- Search functionality by name, student ID, or email
- Filter students by department, course, or year
- Responsive UI design
- RESTful API endpoints

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Node.js 18+ and npm
- MySQL 8.0+
- Angular CLI

## Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend/student-service
   ```

2. Configure MySQL database in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/student_inventory
   spring.datasource.username=root
   spring.datasource.password=root
   ```

3. Build and run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

The backend will start on `http://localhost:8080`

## Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   ng serve
   ```

The frontend will be available at `http://localhost:4200`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/students | Get all students |
| GET | /api/students/{id} | Get student by ID |
| GET | /api/students/studentId/{studentId} | Get student by student ID |
| POST | /api/students | Create a new student |
| PUT | /api/students/{id} | Update a student |
| DELETE | /api/students/{id} | Delete a student |
| GET | /api/students/department/{department} | Get students by department |
| GET | /api/students/course/{course} | Get students by course |
| GET | /api/students/year/{year} | Get students by year |
| GET | /api/students/search?term={term} | Search students |

## Student Entity Fields

- `id` - Auto-generated primary key
- `studentId` - Unique student identifier
- `firstName` - Student's first name
- `lastName` - Student's last name
- `email` - Student's email address
- `phone` - Phone number (optional)
- `course` - Course name (optional)
- `department` - Department name (optional)
- `year` - Academic year (optional)
- `address` - Address (optional)

## Technologies Used

### Backend
- Spring Boot 3.2.0
- Spring Data JPA
- MySQL Connector
- Lombok
- Jakarta Validation

### Frontend
- Angular 19
- TypeScript
- SCSS
- RxJS

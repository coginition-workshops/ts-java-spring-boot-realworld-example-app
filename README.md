# Employee Management System with DynamoDB

A Spring Boot application demonstrating CRUD operations with AWS DynamoDB for employee management.

## Features

- Create, Read, Update, and Delete employees
- AWS DynamoDB integration using AWS SDK v2
- RESTful API endpoints
- Input validation
- Global exception handling
- Docker Compose setup for local DynamoDB

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (for local DynamoDB)

## Project Structure

```
src/main/java/com/example/employeemanagement/
├── EmployeeManagementApplication.java    # Main application class
├── config/
│   └── DynamoDbConfig.java               # DynamoDB configuration
├── controller/
│   └── EmployeeController.java           # REST controller
├── exception/
│   ├── EmployeeNotFoundException.java    # Custom exception
│   ├── ErrorResponse.java                # Error response DTO
│   └── GlobalExceptionHandler.java       # Global exception handler
├── model/
│   ├── Employee.java                     # Employee entity
│   └── EmployeeRequest.java              # Request DTO
├── repository/
│   └── EmployeeRepository.java           # DynamoDB repository
└── service/
    └── EmployeeService.java              # Business logic
```

## Getting Started

### 1. Start Local DynamoDB

```bash
docker-compose up -d
```

### 2. Build the Application

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Create Employee
```bash
POST /api/employees
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "department": "Engineering",
    "position": "Software Engineer",
    "salary": 75000.00,
    "hireDate": "2024-01-15"
}
```

### Get All Employees
```bash
GET /api/employees
```

### Get Employee by ID
```bash
GET /api/employees/{id}
```

### Update Employee
```bash
PUT /api/employees/{id}
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "department": "Engineering",
    "position": "Senior Software Engineer",
    "salary": 95000.00,
    "hireDate": "2024-01-15"
}
```

### Delete Employee
```bash
DELETE /api/employees/{id}
```

## Configuration

The application can be configured via environment variables or `application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `AWS_DYNAMODB_ENDPOINT` | `http://localhost:8000` | DynamoDB endpoint URL |
| `AWS_REGION` | `us-east-1` | AWS region |
| `DYNAMODB_TABLE_NAME` | `Employee` | DynamoDB table name |

## Employee Model

| Field | Type | Description |
|-------|------|-------------|
| employeeId | String | Unique identifier (UUID) |
| firstName | String | Employee's first name |
| lastName | String | Employee's last name |
| email | String | Employee's email address |
| department | String | Department name |
| position | String | Job position/title |
| salary | BigDecimal | Employee's salary |
| hireDate | LocalDate | Date of hire |

## Technologies Used

- Spring Boot 3.2.0
- AWS SDK for Java v2 (DynamoDB)
- DynamoDB Enhanced Client
- Jakarta Validation
- Lombok
- Docker Compose

## Testing with cURL

```bash
# Create an employee
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@example.com",
    "department": "HR",
    "position": "HR Manager",
    "salary": 85000.00,
    "hireDate": "2024-02-01"
  }'

# Get all employees
curl http://localhost:8080/api/employees

# Get employee by ID (replace {id} with actual employee ID)
curl http://localhost:8080/api/employees/{id}

# Update employee
curl -X PUT http://localhost:8080/api/employees/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@example.com",
    "department": "HR",
    "position": "Senior HR Manager",
    "salary": 95000.00,
    "hireDate": "2024-02-01"
  }'

# Delete employee
curl -X DELETE http://localhost:8080/api/employees/{id}
```

## License

This project is for demonstration purposes.

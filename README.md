# Employee Management System

A comprehensive REST API built with Spring Boot for managing employees and departments.

## Features Implemented

### ✅ Core Requirements
- **Create Employee**: POST `/api/employees`
- **Update Employee**: PUT `/api/employees/{id}`
- **Add Department**: POST `/api/departments`
- **Delete Department**: DELETE `/api/departments/{id}` (fails if employees assigned)
- **Update Department**: PUT `/api/departments/{id}`
- **Update Employee's Department**: PUT `/api/employees/{id}/department/{newDepartmentId}`
- **Fetch All Employees**: GET `/api/employees` (paginated)
- **Fetch All Departments**: GET `/api/departments` (paginated)
- **Expand Employees under Departments**: GET `/api/departments?expand=employee`
- **List Employee Name and ID**: GET `/api/employees?lookup=true`

### ✅ Data Models
**Employee Model:**
- ID, Name, Date of Birth, Salary
- Department (Many-to-One relationship)
- Address, Role/Title, Joining Date
- Yearly Bonus Percentage
- Reporting Manager (Self-referencing relationship)

**Department Model:**
- ID, Name, Creation Date
- Department Head (One-to-One with Employee)
- Employees (One-to-Many relationship)

### ✅ Advanced Features
- **Pagination**: All GET endpoints support pagination (default: 20 items per page)
- **Reporting Chain**: GET `/api/employees/{id}/reporting-chain`
- **Analytics**: GET `/api/employees/analytics/average-salary`
- **Data Seeding**: Automatically creates 3 departments and 25 employees on startup

### ✅ Technical Implementation
- **Spring Boot 3.5.6** with Java 17
- **Spring Data JPA** for database operations
- **H2 In-Memory Database** for development
- **Lombok** for reducing boilerplate code
- **Global Exception Handling** for proper error responses
- **JSON Serialization** with proper relationship handling

## API Endpoints

### Employee Endpoints
```
GET    /api/employees                    - Get all employees (paginated)
GET    /api/employees?lookup=true       - Get employee names and IDs only
GET    /api/employees/{id}              - Get employee by ID
POST   /api/employees                   - Create new employee
PUT    /api/employees/{id}              - Update employee
PUT    /api/employees/{id}/department/{deptId} - Move employee to department
GET    /api/employees/{id}/reporting-chain - Get reporting chain
GET    /api/employees/analytics/average-salary - Get average salary
```

### Department Endpoints
```
GET    /api/departments                 - Get all departments (paginated)
GET    /api/departments?expand=employee - Get departments with employees
GET    /api/departments/{id}            - Get department by ID
GET    /api/departments/{id}?expand=employee - Get department with employees
POST   /api/departments                 - Create new department
PUT    /api/departments/{id}            - Update department
DELETE /api/departments/{id}            - Delete department (if no employees)
```

## Database Schema

```sql
-- Departments table
CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    creation_date TIMESTAMP,
    head_id BIGINT,
    FOREIGN KEY (head_id) REFERENCES employees(id)
);

-- Employees table
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    salary DOUBLE,
    department_id BIGINT,
    address VARCHAR(255),
    role VARCHAR(255),
    joining_date DATE,
    yearly_bonus_percentage DOUBLE,
    reporting_manager_id BIGINT,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (reporting_manager_id) REFERENCES employees(id)
);
```

## Running the Application

1. **Prerequisites:**
   - Java 17 or higher
   - Maven 3.6 or higher

2. **Build and Run:**
   ```bash
   mvn clean package
   mvn spring-boot:run
   ```

3. **Access the Application:**
   - API Base URL: `http://localhost:8080`
   - H2 Console: `http://localhost:8080/h2-console`
   - Database URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: (empty)

## Complete API Documentation

### 1. Create Employee
**URL:** `POST /api/employees`
**Request Body:**
```json
{
    "name": "John Doe",
    "dateOfBirth": "1990-05-15",
    "salary": 75000.0,
    "departmentId": 1,
    "address": "123 Main St, City, State",
    "role": "Senior Developer",
    "joiningDate": "2023-01-15",
    "yearlyBonusPercentage": 10.0,
    "reportingManagerId": 1
}
```

### 2. Update Employee
**URL:** `PUT /api/employees/{id}`
**Request Body:**
```json
{
    "name": "John Doe Updated",
    "dateOfBirth": "1990-05-15",
    "salary": 80000.0,
    "departmentId": 1,
    "address": "456 Updated St, City, State",
    "role": "Lead Developer",
    "joiningDate": "2023-01-15",
    "yearlyBonusPercentage": 12.0,
    "reportingManagerId": 1
}
```

### 3. Add Department
**URL:** `POST /api/departments`
**Request Body:**
```json
{
    "name": "Marketing",
    "head": {
        "id": 1
    }
}
```

### 4. Update Department
**URL:** `PUT /api/departments/{id}`
**Request Body:**
```json
{
    "name": "Marketing Updated",
    "head": {
        "id": 2
    }
}
```

### 5. Delete Department
**URL:** `DELETE /api/departments/{id}`
**Note:** Fails if employees are assigned to the department.

### 6. Update Employee's Department
**URL:** `PUT /api/employees/{employeeId}/department/{newDepartmentId}`
**Example:** `PUT /api/employees/2/department/2`

### 7. Fetch All Employees (Paginated)
**URL:** `GET /api/employees?page={page}&size={size}`
**Examples:**
- `GET /api/employees` (default: page=0, size=20)
- `GET /api/employees?page=0&size=5`

### 8. Fetch All Departments (Paginated)
**URL:** `GET /api/departments?page={page}&size={size}`
**Examples:**
- `GET /api/departments` (default: page=0, size=20)
- `GET /api/departments?page=0&size=5`

### 9. Expand Employees under Departments
**URL:** `GET /api/departments/{id}?expand=employee`
**Example:** `GET /api/departments/1?expand=employee`

### 10. List Employee Names and IDs
**URL:** `GET /api/employees?lookup=true&page={page}&size={size}`
**Examples:**
- `GET /api/employees?lookup=true` (default: page=0, size=20)
- `GET /api/employees?lookup=true&page=0&size=5`

### 11. Get Employee by ID
**URL:** `GET /api/employees/{id}`

### 12. Get Department by ID
**URL:** `GET /api/departments/{id}`

### 13. Delete Employee
**URL:** `DELETE /api/employees/{id}`
**Note:** Fails if employee is a department head or has subordinates.

## Additional Endpoints (Extra Features)

### 14. Get Employee Reporting Chain
**URL:** `GET /api/employees/{id}/reporting-chain`

### 15. Get Average Salary Analytics
**URL:** `GET /api/employees/analytics/average-salary`

## Pagination Response Format
All GET endpoints with pagination return responses in this format:
```json
{
    "content": [...],
    "pageable": {
        "pageNumber": 0,
        "pageSize": 20
    },
    "totalElements": 25,
    "totalPages": 2,
    "first": true,
    "last": false,
    "numberOfElements": 20
}
```

## Sample cURL Commands

### Create an Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "dateOfBirth": "1990-05-15",
    "salary": 75000.0,
    "departmentId": 1,
    "address": "123 Main St, City, State",
    "role": "Senior Developer",
    "joiningDate": "2023-01-15",
    "yearlyBonusPercentage": 10.0,
    "reportingManagerId": 1
  }'
```

### Get All Employees (Paginated)
```bash
curl "http://localhost:8080/api/employees?page=0&size=5"
```

### Get Departments with Employees
```bash
curl "http://localhost:8080/api/departments?expand=employee&page=0&size=5"
```

### Move Employee to Department
```bash
curl -X PUT "http://localhost:8080/api/employees/1/department/2"
```

## Project Structure

```
src/main/java/com/example/employeemanagement/
├── controller/
│   ├── EmployeeController.java
│   ├── DepartmentController.java
│   └── GlobalExceptionHandler.java
├── model/
│   ├── Employee.java
│   └── Department.java
├── repository/
│   ├── EmployeeRepository.java
│   └── DepartmentRepository.java
├── service/
│   ├── EmployeeService.java
│   └── DepartmentService.java
├── DataSeeder.java
└── EmployeemanagementApplication.java
```

## Key Features for Interview

1. **Proper Architecture**: Controller → Service → Repository pattern
2. **JPA Relationships**: Proper handling of One-to-Many, Many-to-One, and self-referencing relationships
3. **Pagination**: Implemented using Spring Data's Pageable
4. **Error Handling**: Global exception handler for consistent error responses
5. **Data Seeding**: Automatic creation of test data
6. **Complex Queries**: Custom queries for analytics and reporting chains
7. **JSON Serialization**: Proper handling of circular references with @JsonBackReference and @JsonManagedReference

## Testing

The application includes comprehensive test coverage:
- Unit tests for controllers
- Integration tests for the full application context
- Test data seeding for consistent testing

Run tests with:
```bash
mvn test
```

## Interview Preparation

This solution demonstrates:
- **Spring Boot** best practices
- **JPA/Hibernate** relationship mapping
- **REST API** design principles
- **Database design** with proper foreign key relationships
- **Error handling** and validation
- **Pagination** implementation
- **Complex business logic** (reporting chains, analytics)
- **Code organization** and separation of concerns

The codebase is ready for technical interview discussions and can be easily extended with additional features as requested during the interview.

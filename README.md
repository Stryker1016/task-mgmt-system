# Task Management System

A Spring Boot application for managing tasks, subtasks, and stories within projects.

## Features

- User registration and authentication using JWT
- Task management (create, read, update, delete)
- Subtasks and stories organization
- Task hierarchy with parent-child relationships
- Moving tasks across the project hierarchy
- User workload statistics

## Technologies Used

- Java 11
- Spring Boot 2.7.x
- Spring Data JPA
- Spring Security
- H2 Database (in-memory)
- JSON Web Token (JWT)
- Maven
- Lombok

## API Endpoints

### Authentication

- POST /api/auth/register - Register a new user
- POST /api/auth/login - Authenticate and get JWT token

### Tasks

- GET /api/tasks - Get all tasks for the authenticated user
- GET /api/tasks/{taskId} - Get task by ID
- POST /api/tasks - Create a new task
- POST /api/tasks/{parentTaskId}/subtasks - Create a subtask
- PUT /api/tasks/{taskId} - Update a task
- DELETE /api/tasks/{taskId} - Delete a task
- PUT /api/tasks/{taskId}/move/{newParentId} - Move a task to a new parent
- GET /api/tasks/workload/{userId} - Get workload statistics for a user

### Stories

- GET /api/stories - Get all stories
- GET /api/stories/{storyId} - Get story by ID
- POST /api/stories - Create a new story
- PUT /api/stories/{storyId} - Update a story
- DELETE /api/stories/{storyId} - Delete a story
- POST /api/stories/{storyId}/tasks/{taskId} - Add a task to a story
- DELETE /api/stories/{storyId}/tasks/{taskId} - Remove a task from a story

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 11
- Maven 3.x

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application using Maven:
   ```
   ./mvnw spring-boot:run
   ```
4. The application will start on port 8080
5. Access the H2 database console at: http://localhost:8080/h2-console

### Testing the API

You can use tools like Postman or cURL to test the API endpoints.

Example:

```bash
# Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user1", "email":"user1@example.com", "password":"password123"}'

# Login and get JWT token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1", "password":"password123"}'

# Create a new task (use the JWT token from the login response)
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Task 1", "description":"Description for Task 1", "deadline":"2025-06-30T12:00:00"}'
```

## Performance Considerations

- Execution time is optimized to be under 3 seconds for all operations
- Memory usage is limited to less than 2GB

## Future Improvements

- Add role-based authorization
- Implement project management features
- Add email notifications for task assignments and deadline reminders
- Create a frontend interface

# Task Manager API with AI Suggestions

This project is a Java Spring Boot REST API for managing personal tasks. It supports standard CRUD operations, uses an H2 in-memory database for local development, includes a minimal static UI, and provides an AI-powered endpoint that converts natural language input into structured task data.

---

## Setup

### Requirements

- Java 17
- Maven Wrapper (included in the project)

  This project was built and tested with Java 17. Please run it with Java 17, as the test suite may not run correctly with newer Java versions such as Java 23.

### Clone the Repository

```bash
git clone https://github.com/cesar17e/task-manager-api.git
cd task-manager-api
```

Alternatively, use the ZIP file included with the submission.

---

## How to Run

Start the application with:

```bash
./mvnw spring-boot:run
```

The application will run at:

```
http://localhost:8080
```

---

## Static UI

A minimal browser UI is available at:

```
http://localhost:8080/
```

The UI supports:

- Viewing all tasks
- Creating tasks
- Deleting tasks
- Generating AI task suggestions

---

## API Endpoints

### Task CRUD Endpoints

* POST   /tasks
* GET    /tasks
* GET    /tasks/{id}
* PUT    /tasks/{id}
* DELETE /tasks/{id}

### AI Suggestion Endpoint

* POST   /tasks/suggest

---

## AI Task Suggestion

The AI endpoint accepts plain-language input and returns a structured task suggestion.

### Example Request

```json
{
  "input": "Finish my project by Friday, high priority"
}
```

### Example Response

```json
{
  "title": "Finish project",
  "description": null,
  "dueDate": "2026-05-02",
  "priority": "HIGH",
  "status": "TODO"
}
```

### Notes

- The AI suggestion endpoint is stateless  
- It does not save tasks to the database  
- It uses the OpenAI API  
- It includes fallback handling if the API call fails or returns invalid data  

---

## OpenAI API Key

To use the AI suggestion endpoint, set your OpenAI API key before running the application: Within application.properties

```bash
OPENAI_API_KEY=your_api_key_here
```

If no API key is provided, the endpoint still returns a safe fallback response.

---

## Testing
Make sure Java 17 is active before running the tests.

Run the test suite with:

```bash
./mvnw test
```

### Test Coverage Includes

- Unit tests for the task service layer  
- Integration tests for CRUD endpoints  
- AI service tests using mocked OpenAI responses  

### Current Results

```
Tests run: 14
Failures: 0
Errors: 0
Skipped: 0
```

---

## Design Notes

- Layered architecture: model, repository, service, controller, DTO, exception  
- Controllers handle HTTP requests and delegate to services  
- Task CRUD logic is handled by `TaskService`  
- AI suggestion logic is isolated in `AiTaskService`  
- The AI endpoint does not perform database writes  
- Task priority defaults to `MEDIUM` when not provided  
- Task status defaults to `TODO` when not provided  
- Global error handling ensures consistent validation and error responses  

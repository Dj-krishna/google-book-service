# Personal Book List with Google Books Integration

## Context
You have a Spring Boot project with a REST endpoint `/books` that returns
all books from an in-memory H2 database. The code includes a `Book` entity,
`BookRepository`, `BookController`, and a Google Books integration (`/books/google`)
exposing a search that returns the upstream Google schema via `GoogleBookService`.

## Using the Google Books API
* Base URL: `https://www.googleapis.com/books/v1`
* Search endpoint: `GET /volumes?q={query}` (e.g., `q=effective+java`, optional `maxResults`, `startIndex`).
* Volume details endpoint: `GET /volumes/{id}` to fetch a single book by Google volume ID.
* This project uses `GoogleBookService` with a configurable base URL. Set
  `google.books.base-url` in `application.properties` (or override in tests)
  to point to the real API or a mock server. The search route is exposed as
  `GET /google?q={query}` returning the upstream Google schema.

## API Endpoints

| Method | Path                | Description                                       |
|--------|---------------------|---------------------------------------------------|
| GET    | `/books`            | List all books in the personal reading list       |
| GET    | `/google?q={query}` | Search Google Books (returns upstream JSON as-is)  |
| POST   | `/books/{googleId}` | Add a book from Google Books by volume ID (201)    |

## Project Structure

```
com.example.demo
├── controller/          BookController (thin REST layer)
├── service/             BookService (business logic, validation)
├── mapper/              BookMapper (MapStruct: GoogleVolume → Book)
├── exception/           GlobalExceptionHandler, custom exceptions
├── dto/                 ErrorResponse
├── db/                  Book entity, BookRepository
├── google/              GoogleBook, GoogleVolume, GoogleBookService
└── DemoApplication.java
```

## Prerequisites

* **Java 17** or later
* **Maven 3.9+** (the Maven Wrapper `mvnw` is included)
* A **Google Books API key** (get one from the [Google Cloud Console](https://console.cloud.google.com/apis/credentials))

## Build & Run

### 1. Set your API key

**Windows (PowerShell):**
```powershell
$env:GOOGLE_BOOKS_API_KEY = "your-api-key-here"
```

**Linux / macOS:**
```bash
export GOOGLE_BOOKS_API_KEY=your-api-key-here
```

### 2. Build the project

```bash
./mvnw clean package
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

### 4. Run the tests

```bash
./mvnw test
```

> **Note:** Integration and smoke tests that hit the real Google Books API
> are automatically **skipped** if `GOOGLE_BOOKS_API_KEY` is not set.
> All other tests (unit, MockWebServer-based) run without any API key.

## Test Coverage

| Test Class                           | Layer       | Approach                            |
|--------------------------------------|-------------|-------------------------------------|
| `BookControllerTests`                | Controller  | MockMvc + @MockitoBean              |
| `BookServiceTests`                   | Service     | Mockito (pure unit tests)           |
| `BookRepositoryTests`                | Repository  | @SpringBootTest + @Transactional    |
| `GoogleBookServiceMockServerTests`   | Google API  | MockWebServer (all error codes)     |
| `GoogleBookServiceSmokeTests`        | Google API  | Real API (skippable)                |
| `BookIntegrationTests`              | Integration | Real API + real H2 DB (skippable)   |
| `GlobalExceptionHandlerTests`        | Exception   | Pure unit tests                     |
| `DemoApplicationTests`              | App         | Context load                        |

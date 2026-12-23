# Expense Tracker
![CI](https://github.com/orija7263/expense-tracker/actions/workflows/ci.yml/badge.svg)

An expense tracker REST API built with Spring Boot and PostgreSQL. 
In progress: a Python machine learning service, trained on real bank transactions,
that will suggest a category for each new expense.

## Tech stack

- **Java 21 + Spring Boot**: REST API for creating, reading, updating, and deleting expenses
- **PostgreSQL**: stores expenses permanently
- **Spring Data JPA/Hibernate**: saves and loads data without writing SQL by hand
- **Jakarta Bean Validation**:  rejects bad input (empty title, negative amount) with clear 400 errors
- **Docker + Docker Compose**: runs the API and database together with one command
- **JUnit 5 + Mockito**: unit tests for the service layer, with a mocked repository
- **GitHub Actions**: runs all tests automatically on every push
- **Python, pandas, scikit-learn** *(in progress)*: ML service that will suggest a category for each new expense

## How to run it 

**You need:** [Docker Desktop](https://www.docker.com/products/docker-desktop/). Java 21 is only needed if you want to run the tests.

1. Clone the repo:
   ```bash
   git clone https://github.com/orija7263/expense-tracker.git
   cd expense-tracker
   ```
2. Create your local settings file:
   ```bash
   cp .env.example .env
   ```
3. Start the API and the database:
   ```bash
   docker compose up --build
   ```
   The API runs at `http://localhost:8080`.
4. Try it:
   ```bash
   # add an expense
   curl -X POST http://localhost:8080/expenses -H "Content-Type: application/json" -d '{"title":"Chipotle","amount":12.50,"category":"FOOD","date":"2026-12-23"}'

   # list all expenses
   curl http://localhost:8080/expenses
   ```
5. Run the tests (the database must be running first):
   ```bash
   docker compose up -d db
   ./mvnw test
   ```

## API endpoints

| Method | Endpoint | What it does                               |
|---|---|--------------------------------------------|
| `GET` | `/expenses` | List all expenses                          |
| `GET` | `/expenses?category=FOOD` | List expenses in one category              |
| `GET` | `/expenses/{id}` | Get one expense (404 if not found)         |
| `POST` | `/expenses` | Create an expense (201, or 400 if invalid) |
| `PUT` | `/expenses/{id}` | Update an expense(404 if not found)        |
| `DELETE` | `/expenses/{id}` | Delete an expense (204)                    |

**Categories:** `FOOD`, `GROCERIES`, `TRANSPORTATION`, `SHOPPING`, `RENT`, `EDUCATION`, `HEALTH`, `ENTERTAINMENT`, `PERSONAL_CARE`, `OTHER`
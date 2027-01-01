# Expense Tracker with ML Auto-Categorization
![CI](https://github.com/orija7263/expense-tracker/actions/workflows/ci.yml/badge.svg)

An expense tracker built with Spring Boot and PostgreSQL, with a Python machine learning service that
picks a category for each new expense. When the model isn't confident, the app flags the expense for
review and asks you to confirm instead of guessing silently.


https://github.com/user-attachments/assets/64cab3c0-88bf-41f0-96d0-846ba05d408c


## Tech stack

- **Java 21 + Spring Boot**: REST API for creating, reading, updating, and deleting expenses
- **PostgreSQL**: stores expenses permanently
- **Spring Data JPA/Hibernate**: saves and loads data without writing SQL by hand
- **Jakarta Bean Validation**: rejects bad input (empty title, negative amount) with clear 400 errors
- **Docker + Docker Compose**: runs the API, ML service, and database together with one command
- **JUnit 5 + Mockito**: unit tests for the service layer, with a mocked repository
- **GitHub Actions**: runs all tests automatically on every push
- **Python, FastAPI, scikit-learn**: ML service that predicts a category and a confidence score
- **pytest**: tests for the ML service (also run in GitHub Actions)

## How the AI categorization works

- Leave the category out when adding an expense, and Spring Boot sends the title to the ML service.
- The model returns a category and a confidence score (0 to 1).
- Confidence of 0.5 or more: the category is filled in automatically.
- Below 0.5: the expense is saved with the model's guess and marked `needsReview`, so you can confirm or fix it.
- If the ML service is down, the expense is still saved as `OTHER` and flagged for review. The ML never blocks saving.

**Model:** CountVectorizer + Logistic Regression, trained on 491 of my own real bank transactions.

| Metric | Value |
|---|---|
| Baseline (always guess the most common category) | 46% |
| Accuracy | 95% (up from 91% after fixing inconsistent labels) |
| Macro F1 | 0.84 |
| Flagged at the 0.5 threshold | 9 of 99 test expenses, catching 4 of the 5 wrong predictions |

The test set is small (99 rows), and I used it while tuning, so these numbers are a bit optimistic.

**Privacy:** the real bank data and the trained model are gitignored and never go into Docker images. Fresh clones and CI train a demo model from a made-up dataset (`ml-service/demo/sample.csv`).

## How to run it

**You need:** [Docker Desktop](https://www.docker.com/products/docker-desktop/). Java 21 and Python 3.12 are only needed if you want to run the tests.

1. Clone the repo:
   ```bash
   git clone https://github.com/orija7263/expense-tracker.git
   cd expense-tracker
   ```
2. Create your local settings file:
   ```bash
   cp .env.example .env
   ```
3. Start the API, ML service, and database:
   ```bash
   docker compose up --build
   ```
   The web page and API run at `http://localhost:8080`, and the ML service's API docs at `http://localhost:8000/docs`.
4. Try it:
   ```bash
   # add an expense with a category
   curl -X POST http://localhost:8080/expenses -H "Content-Type: application/json" -d '{"title":"Chipotle","amount":12.50,"category":"FOOD","date":"2026-12-23"}'

   # let the AI pick the category (no "category" field)
   curl -X POST http://localhost:8080/expenses -H "Content-Type: application/json" -d '{"title":"uber trip","amount":15.00,"date":"2026-12-23"}'

   # list all expenses
   curl http://localhost:8080/expenses
   ```
5. Run the Java tests (the database must be running first):
   ```bash
   docker compose up -d db
   ./mvnw test
   ```
6. Run the Python tests:
   ```bash
   cd ml-service
   pip install -r requirements-dev.txt
   python train.py demo/sample.csv
   pytest
   ```

## API endpoints

| Method | Endpoint | What it does |
|---|---|---|
| `GET` | `/expenses` | List all expenses |
| `GET` | `/expenses?category=FOOD` | List expenses in one category |
| `GET` | `/expenses/{id}` | Get one expense (404 if not found) |
| `GET` | `/expenses/review` | List expenses flagged for review |
| `POST` | `/expenses` | Create an expense (201, or 400 if invalid) |
| `PUT` | `/expenses/{id}` | Update an expense (404 if not found) |
| `DELETE` | `/expenses/{id}` | Delete an expense (204) |


**Categories:** `FOOD`, `GROCERIES`, `TRANSPORTATION`, `SHOPPING`, `RENT`, `EDUCATION`, `HEALTH`, `ENTERTAINMENT`, `PERSONAL_CARE`, `OTHER`

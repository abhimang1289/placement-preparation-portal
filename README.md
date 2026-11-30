# Placement Preparation Portal

A web app where students prepare for campus placements: they register, take
timed aptitude and technical quizzes, see their score instantly, track past
results and upload their resume. Admins manage questions, students and results.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3 |
| Database | H2 (file database, no separate install needed) |
| Data access | Spring Data JPA (Hibernate) |
| Passwords | BCrypt hashing |
| Frontend | HTML, CSS, JavaScript (plain, no framework) |

## Features

**Student**
- Register and login
- Take a quiz (Aptitude or Technical) — 10 multiple-choice questions, 10-minute timer
- Instant result with score, correct answers count and attempted count
- View all past results on the dashboard
- Upload resume (PDF / DOC / DOCX, max 5 MB) and download it later

**Admin**
- Login with the admin account
- Add, edit and delete questions (category, 4 options, correct answer)
- View all registered students and whether they uploaded a resume
- View every student's quiz results

## How to Run (local)

Requirements: **Java 17+** and **Maven** installed.

```bash
# 1. Go to the project folder
cd placement-preparation-portal

# 2. Build (downloads dependencies on first run)
mvn clean package -DskipTests

# 3. Run
java -jar target/placement-preparation-portal-1.0.0.jar
```

Then open **http://localhost:8080** in the browser.

On the first run the app creates the database (`./data/placementdb`) and seeds
demo data automatically. Data survives restarts.

## Demo Logins

| Role | Email | Password |
|---|---|---|
| Student | demo@student.com | demo123 |
| Admin | admin@portal.com | admin123 |

You can also register a new student account from the login page.

## Useful URLs

| URL | What it is |
|---|---|
| http://localhost:8080 | Home page |
| http://localhost:8080/login.html | Login / register |
| http://localhost:8080/dashboard.html | Student dashboard |
| http://localhost:8080/admin.html | Admin panel |
| http://localhost:8080/h2-console | H2 database console (JDBC URL: `jdbc:h2:file:./data/placementdb`, user `sa`, no password) |

## API (for reference)

| Method | Endpoint | Who | What it does |
|---|---|---|---|
| POST | /api/auth/register | anyone | Register a student |
| POST | /api/auth/login | anyone | Login (creates a session) |
| POST | /api/auth/logout | logged in | Logout |
| GET | /api/auth/me | logged in | Current user |
| GET | /api/quiz/start?category=APTITUDE | student | 10 shuffled questions (answers hidden) |
| POST | /api/quiz/submit | student | Submit answers, get score |
| GET | /api/quiz/my-results | student | My past results |
| POST | /api/resume/upload | student | Upload resume file |
| GET | /api/resume/mine | student | Download my resume |
| GET | /api/admin/questions | admin | All questions |
| POST/PUT/DELETE | /api/admin/questions | admin | Manage questions |
| GET | /api/admin/students | admin | All students |
| GET | /api/admin/results | admin | All quiz attempts |

## Project Structure

```
src/main/java/com/placement/portal/
  PlacementPortalApplication.java   # main() — starts Spring Boot
  model/                            # User, Question, QuizAttempt (JPA entities = DB tables)
  repository/                       # UserRepository, QuestionRepository, QuizAttemptRepository
  service/                          # QuizService — quiz logic (pick questions, score answers)
  controller/                       # AuthController, QuizController, AdminController, ResumeController
  config/                           # AuthInterceptor, WebConfig — login checks
  seed/                             # DataSeeder — demo accounts + 20 questions on first run
src/main/resources/
  application.properties            # port, database, upload limits
  static/                           # index, login, dashboard, quiz, admin pages + CSS
```

## Notes

- Passwords are stored as BCrypt hashes, never as plain text.
- Quiz questions are sent to the browser **without** correct answers; scoring
  happens on the server, so the score cannot be faked from the browser.
- The H2 database file is used instead of MySQL so the project runs anywhere
  with just Java + Maven. Switching to MySQL only needs a dependency and
  3 lines in `application.properties` (see INTERVIEW_NOTES.md).

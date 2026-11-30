# Placement Preparation Portal — Interview Notes

Short, simple lines to explain this project in an interview. Read this file
before the interview, then explain it in your own words — do not memorise
it word for word.

## 1. "Tell me about this project" (30-second answer)

> "I built a Placement Preparation Portal for college students. Students
> register and log in, take timed aptitude and technical quizzes, see their
> score instantly, track their past results, and upload their resume.
> Admins log in separately and manage the questions, students and results.
> I built it with Java and Spring Boot on the backend, H2 as the database,
> and plain HTML, CSS and JavaScript on the frontend."

## 2. How the project is put together (architecture)

```
Browser (HTML/CSS/JS)
        |  fetch() calls, JSON
        v
Controllers (@RestController)     <- AuthController, QuizController,
        |                            AdminController, ResumeController
        v
Service (QuizService)             <- quiz logic: pick 10 questions,
        |                            check answers, calculate score
        v
Repositories (Spring Data JPA)    <- UserRepository, QuestionRepository,
        |                            QuizAttemptRepository
        v
Database (H2 file)                <- users, questions, quiz_attempts tables
```

- **Model:** `User`, `Question`, `QuizAttempt` are JPA entities — one Java
  class = one database table, one field = one column.
- **Repository:** Spring Data JPA interfaces. Writing `findByEmail(String email)`
  is enough — Spring writes the SQL for you.
- **Controller:** a class with `@RestController` that receives HTTP requests
  and returns JSON. Example: `GET /api/quiz/start?category=APTITUDE`.
- **Service:** `QuizService` holds the quiz logic so controllers stay thin.
- **Auth:** after login, the user id is stored in the HTTP session.
  `AuthInterceptor` checks the session before every `/api/**` request, and
  checks the role is `ADMIN` for `/api/admin/**`.
- **Security:** passwords are stored as BCrypt hashes, never plain text.
  The quiz sends questions to the browser **without** correct answers, and
  scoring happens on the server — so the score cannot be faked.
- **Seeding:** `DataSeeder` (a `CommandLineRunner`) runs once at startup and
  creates the demo admin, the demo student and 20 questions if the
  database is empty.

## 3. Basic Spring Boot questions (with short answers)

**Q: What is Spring Boot?**
> Spring Boot is a framework that makes it easy to build a Java web app.
> It gives you an embedded Tomcat server, so you run one JAR file and the
> app starts — no separate server installation. It also auto-configures
> things like the database connection from `application.properties`.

**Q: What is a REST controller?**
> A class marked `@RestController`. Each method handles one URL, like
> `@GetMapping("/api/quiz/start")`, and returns data (JSON) instead of a
> web page. The frontend calls these URLs with `fetch()`.

**Q: What is JPA / Spring Data JPA?**
> JPA maps Java classes to database tables. Spring Data JPA gives you a
> `Repository` interface — you only declare methods like `findByEmail`,
> and Spring generates the SQL and the implementation for you.

**Q: What is dependency injection?**
> Instead of creating objects with `new`, Spring creates them and passes
> them into your class through the constructor. Example: the controller
> receives `UserRepository` in its constructor — Spring supplies it.

**Q: How does login work here?**
> The user sends email + password. The controller loads the user by email
> and checks the password with `BCryptPasswordEncoder.matches()`. If it
> matches, the user id and role are saved in the HTTP session. Later
> requests are checked by `AuthInterceptor`.

**Q: What is H2, and why not MySQL here?**
> H2 is a small database that runs as a file inside the project — no
> separate MySQL server to install, so the project runs anywhere with just
> Java and Maven. The resume says MySQL because that was the original
> plan; switching to MySQL only needs the MySQL dependency and changing
> the `spring.datasource.*` lines in `application.properties`. The JPA
> code stays exactly the same.

**Q: What would you improve next?**
> Add a real MySQL database, email-based password reset, quiz categories
> per company (TCS, Infosys, Wipro), and a leaderboard. Also add unit
> tests for the scoring logic in `QuizService`.

## 4. Demo flow (show it live in an interview)

1. Open http://localhost:8080, login as `demo@student.com` / `demo123`.
2. Start the Aptitude quiz, answer a few questions, submit — score shows instantly.
3. Open "My Past Results" — the attempt is saved.
4. Upload a resume (any small PDF).
5. Logout, login as `admin@portal.com` / `admin123` — add a question,
   see the student list and all results.

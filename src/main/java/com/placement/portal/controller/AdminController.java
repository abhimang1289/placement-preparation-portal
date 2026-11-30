package com.placement.portal.controller;

import com.placement.portal.model.Question;
import com.placement.portal.model.QuizAttempt;
import com.placement.portal.model.User;
import com.placement.portal.repository.QuestionRepository;
import com.placement.portal.repository.QuizAttemptRepository;
import com.placement.portal.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin side (role ADMIN only — checked by AuthInterceptor):
 * manage questions, see all students, see everyone's results.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final QuizAttemptRepository attemptRepository;

    public AdminController(QuestionRepository questionRepository,
                           UserRepository userRepository,
                           QuizAttemptRepository attemptRepository) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
    }

    // ---------- Questions ----------

    /** All questions, including correct answers (admin only). */
    @GetMapping("/questions")
    public ResponseEntity<List<Question>> allQuestions() {
        return ResponseEntity.ok(questionRepository.findAll());
    }

    /** Add a new question. */
    @PostMapping("/questions")
    public ResponseEntity<Question> addQuestion(@RequestBody Question question) {
        return ResponseEntity.ok(questionRepository.save(question));
    }

    /** Edit an existing question. */
    @PutMapping("/questions/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id,
                                                   @RequestBody Question updated) {
        return questionRepository.findById(id)
                .map(q -> {
                    q.setCategory(updated.getCategory());
                    q.setQuestionText(updated.getQuestionText());
                    q.setOptionA(updated.getOptionA());
                    q.setOptionB(updated.getOptionB());
                    q.setOptionC(updated.getOptionC());
                    q.setOptionD(updated.getOptionD());
                    q.setCorrectOption(updated.getCorrectOption());
                    q.setMarks(updated.getMarks());
                    return ResponseEntity.ok(questionRepository.save(q));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** Delete a question. */
    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Map<String, Object>> deleteQuestion(@PathVariable Long id) {
        Map<String, Object> out = new HashMap<>();
        if (!questionRepository.existsById(id)) {
            out.put("error", "Question not found");
            return ResponseEntity.status(404).body(out);
        }
        questionRepository.deleteById(id);
        out.put("message", "Question deleted");
        return ResponseEntity.ok(out);
    }

    // ---------- Students ----------

    /** All registered students (with resume status). */
    @GetMapping("/students")
    public ResponseEntity<List<Map<String, Object>>> allStudents() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (User u : userRepository.findByRole("STUDENT")) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getName());
            m.put("email", u.getEmail());
            m.put("resumeFileName", u.getResumeFileName());
            m.put("createdAt", u.getCreatedAt().toString());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    // ---------- Results ----------

    /** Every student's quiz attempts, latest first. */
    @GetMapping("/results")
    public ResponseEntity<List<Map<String, Object>>> allResults() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (QuizAttempt a : attemptRepository.findAllByOrderByAttemptedAtDesc()) {
            Map<String, Object> m = new HashMap<>();
            m.put("studentName", a.getUser().getName());
            m.put("studentEmail", a.getUser().getEmail());
            m.put("category", a.getCategory());
            m.put("score", a.getScore());
            m.put("totalMarks", a.getTotalMarks());
            m.put("correctCount", a.getCorrectCount());
            m.put("totalQuestions", a.getTotalQuestions());
            m.put("attemptedAt", a.getAttemptedAt().toString());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }
}

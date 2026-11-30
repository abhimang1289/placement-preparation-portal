package com.placement.portal.controller;

import com.placement.portal.model.QuizAttempt;
import com.placement.portal.model.User;
import com.placement.portal.repository.QuizAttemptRepository;
import com.placement.portal.repository.UserRepository;
import com.placement.portal.service.QuizService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Student side: start a quiz, submit answers, see past results.
 */
@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;
    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public QuizController(QuizService quizService,
                          QuizAttemptRepository attemptRepository,
                          UserRepository userRepository) {
        this.quizService = quizService;
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
    }

    private User currentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userId == null ? null : userRepository.findById(userId).orElse(null);
    }

    /** Start a quiz: 10 shuffled questions of the category, correct answers hidden. */
    @GetMapping("/start")
    public ResponseEntity<Map<String, Object>> start(@RequestParam String category) {
        if (!category.equals("APTITUDE") && !category.equals("TECHNICAL")) {
            Map<String, Object> out = new HashMap<>();
            out.put("error", "Category must be APTITUDE or TECHNICAL");
            return ResponseEntity.badRequest().body(out);
        }
        Map<String, Object> out = new HashMap<>();
        out.put("category", category);
        out.put("questions", quizService.startQuiz(category));
        return ResponseEntity.ok(out);
    }

    /**
     * Submit a finished quiz.
     * Body: { "category": "APTITUDE",
     *         "questionIds": [1, 2, 3],
     *         "answers": { "1": "B", "2": "A" } }
     */
    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submit(@RequestBody Map<String, Object> body,
                                                      HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            Map<String, Object> out = new HashMap<>();
            out.put("error", "Please login first");
            return ResponseEntity.status(401).body(out);
        }

        String category = (String) body.get("category");

        List<Long> questionIds = new ArrayList<>();
        for (Object id : (List<?>) body.getOrDefault("questionIds", List.of())) {
            questionIds.add(Long.valueOf(id.toString()));
        }

        Map<Long, String> answers = new HashMap<>();
        Map<?, ?> rawAnswers = (Map<?, ?>) body.getOrDefault("answers", Map.of());
        for (Map.Entry<?, ?> entry : rawAnswers.entrySet()) {
            answers.put(Long.valueOf(entry.getKey().toString()), entry.getValue().toString());
        }

        return ResponseEntity.ok(quizService.submitQuiz(user, category, questionIds, answers));
    }

    /** The logged-in student's own past results, latest first. */
    @GetMapping("/my-results")
    public ResponseEntity<List<Map<String, Object>>> myResults(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (QuizAttempt a : attemptRepository.findByUserOrderByAttemptedAtDesc(user)) {
            Map<String, Object> m = new HashMap<>();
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

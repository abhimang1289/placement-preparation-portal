package com.placement.portal.service;

import com.placement.portal.model.Question;
import com.placement.portal.model.QuizAttempt;
import com.placement.portal.model.User;
import com.placement.portal.repository.QuestionRepository;
import com.placement.portal.repository.QuizAttemptRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The quiz logic lives here, separate from the controllers.
 * 1. startQuiz()  -> pick 10 questions of a category, shuffle them,
 *                    and hide the correct answers before sending to the browser.
 * 2. submitQuiz() -> compare the student's answers with the correct
 *                    ones, calculate the score, and save the attempt.
 */
@Service
public class QuizService {

    private static final int QUESTIONS_PER_QUIZ = 10;

    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;

    public QuizService(QuestionRepository questionRepository,
                       QuizAttemptRepository attemptRepository) {
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
    }

    /** Questions for a quiz, without correct answers (so nobody can cheat by viewing the JSON). */
    public List<Map<String, Object>> startQuiz(String category) {
        List<Question> questions = new ArrayList<>(questionRepository.findByCategory(category));
        Collections.shuffle(questions);

        List<Question> picked = questions.size() > QUESTIONS_PER_QUIZ
                ? questions.subList(0, QUESTIONS_PER_QUIZ)
                : questions;

        List<Map<String, Object>> result = new ArrayList<>();
        for (Question q : picked) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", q.getId());
            map.put("questionText", q.getQuestionText());
            map.put("optionA", q.getOptionA());
            map.put("optionB", q.getOptionB());
            map.put("optionC", q.getOptionC());
            map.put("optionD", q.getOptionD());
            map.put("marks", q.getMarks());
            result.add(map);
        }
        return result;
    }

    /**
     * questionIds: the ids of the questions that were in this quiz
     *              (startQuiz sends 10 shuffled questions).
     * answers: { "questionId": "A" } — the option the student picked.
     * Returns a map with score, totalMarks, correctCount and totalQuestions,
     * and saves the attempt in the database.
     */
    public Map<String, Object> submitQuiz(User user, String category,
                                          List<Long> questionIds,
                                          Map<Long, String> answers) {
        List<Question> questions = questionRepository.findAllById(questionIds);

        int score = 0;
        int totalMarks = questions.stream().mapToInt(Question::getMarks).sum();
        int correctCount = 0;
        int attempted = 0;

        for (Question q : questions) {
            String picked = answers.get(q.getId());
            if (picked == null) {
                continue; // question was in the quiz but not attempted
            }
            attempted++;
            if (picked.equalsIgnoreCase(q.getCorrectOption())) {
                score += q.getMarks();
                correctCount++;
            }
        }

        QuizAttempt attempt = new QuizAttempt(user, category, score, totalMarks,
                correctCount, questions.size());
        attemptRepository.save(attempt);

        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        result.put("totalMarks", totalMarks);
        result.put("correctCount", correctCount);
        result.put("totalQuestions", questions.size());
        result.put("attempted", attempted);
        result.put("category", category);
        return result;
    }
}

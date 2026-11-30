package com.placement.portal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One row = one finished quiz attempt by one student.
 * Stores the score so the student can see past results
 * and the admin can see every student's performance.
 */
@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String category;

    private int score;

    private int totalMarks;

    private int correctCount;

    private int totalQuestions;

    private LocalDateTime attemptedAt = LocalDateTime.now();

    public QuizAttempt() {}

    public QuizAttempt(User user, String category, int score, int totalMarks,
                       int correctCount, int totalQuestions) {
        this.user = user;
        this.category = category;
        this.score = score;
        this.totalMarks = totalMarks;
        this.correctCount = correctCount;
        this.totalQuestions = totalQuestions;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }

    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(LocalDateTime attemptedAt) { this.attemptedAt = attemptedAt; }
}

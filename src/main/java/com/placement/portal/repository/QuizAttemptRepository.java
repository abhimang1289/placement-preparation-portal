package com.placement.portal.repository;

import com.placement.portal.model.QuizAttempt;
import com.placement.portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA creates the implementation automatically.
 */
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    // Latest attempts first, for one student
    List<QuizAttempt> findByUserOrderByAttemptedAtDesc(User user);

    // Latest attempts first, for the admin (everyone)
    List<QuizAttempt> findAllByOrderByAttemptedAtDesc();
}

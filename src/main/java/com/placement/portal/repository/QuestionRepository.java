package com.placement.portal.repository;

import com.placement.portal.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA creates the implementation automatically.
 */
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCategory(String category);
}

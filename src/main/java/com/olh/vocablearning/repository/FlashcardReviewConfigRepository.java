package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardReviewConfigRepository extends JpaRepository<FlashcardReviewConfig, Integer> {
    Optional<FlashcardReviewConfig> findByUserId(Integer userId);
    
    List<FlashcardReviewConfig> findByIsActiveTrue();
    
    boolean existsByUserId(Integer userId);
}

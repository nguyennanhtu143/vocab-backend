package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FlashcardSettingsRepository extends JpaRepository<FlashcardSettings, Integer> {
    Optional<FlashcardSettings> findByUserId(Integer userId);
} 
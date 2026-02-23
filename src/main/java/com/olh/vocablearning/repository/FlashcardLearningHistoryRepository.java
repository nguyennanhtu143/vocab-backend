package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardLearningHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FlashcardLearningHistoryRepository extends JpaRepository<FlashcardLearningHistory, Integer> {
  Optional<FlashcardLearningHistory> findByUserIdAndFlashcardId(Integer userId, Integer flashcardId);

  @Modifying
  @Query(value = "INSERT INTO flashcard_learning_history (user_id, flashcard_id, status, next_review_date, ease_factor, interval, repetitions) " +
        "VALUES (:userId, :flashcardId, :status, :nextReviewDate, :easeFactor, :interval, :repetitions) " +
        "ON CONFLICT (user_id, flashcard_id) DO UPDATE SET " +
        "status = EXCLUDED.status, " +
        "next_review_date = EXCLUDED.next_review_date, " +
        "ease_factor = EXCLUDED.ease_factor, " +
        "interval = EXCLUDED.interval, " +
        "repetitions = EXCLUDED.repetitions",
        nativeQuery = true)
  void upsert(@Param("userId") Integer userId,
              @Param("flashcardId") Integer flashcardId,
              @Param("status") String status,
              @Param("nextReviewDate") Long nextReviewDate,
              @Param("easeFactor") Float easeFactor,
              @Param("interval") Integer interval,
              @Param("repetitions") Integer repetitions);
} 
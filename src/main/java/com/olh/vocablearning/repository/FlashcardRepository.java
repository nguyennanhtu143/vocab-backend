package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.Flashcard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FlashcardRepository extends JpaRepository<Flashcard, Integer> {
  Page<Flashcard> findByDeckIdAndIsActiveTrue(Integer deckId, Pageable pageable);

  @Query("SELECT MAX(f.orderIndex) FROM Flashcard f WHERE f.deckId = :deckId AND f.isActive = true")
  Integer findMaxOrderIndexByDeckId(@Param("deckId") Integer deckId);
} 
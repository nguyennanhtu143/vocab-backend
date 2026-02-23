package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardErrorList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardErrorListRepository extends JpaRepository<FlashcardErrorList, Integer> {
  
  Optional<FlashcardErrorList> findByUserIdAndFlashcardIdAndIsActive(Integer userId, Integer flashcardId, Boolean isActive);
  
  List<FlashcardErrorList> findByUserIdAndIsActiveOrderByLastErrorTimeDesc(Integer userId, Boolean isActive);
  
  Page<FlashcardErrorList> findByUserIdAndIsActiveOrderByLastErrorTimeDesc(Integer userId, Boolean isActive, Pageable pageable);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.isActive = true AND fel.isMastered = false " +
         "AND fel.nextReviewTime <= :currentTime " +
         "ORDER BY fel.errorCount DESC, fel.lastErrorTime DESC")
  List<FlashcardErrorList> findCardsForReview(@Param("userId") Integer userId, 
                                              @Param("currentTime") Long currentTime, 
                                              Pageable pageable);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.deckId = :deckId AND fel.isActive = true " +
         "ORDER BY fel.errorCount DESC, fel.lastErrorTime DESC")
  List<FlashcardErrorList> findByUserIdAndDeckIdOrderByErrorCount(@Param("userId") Integer userId, 
                                                                  @Param("deckId") Integer deckId);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.deckId = :deckId AND fel.isActive = true " +
         "ORDER BY fel.errorCount DESC, fel.lastErrorTime DESC")
  List<FlashcardErrorList> findByUserIdAndDeckIdOrderByErrorCountWithLimit(@Param("userId") Integer userId, 
                                                                          @Param("deckId") Integer deckId, 
                                                                          Pageable pageable);
  
  @Query("SELECT COUNT(fel) FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.isActive = true AND fel.isMastered = false")
  Long countActiveErrorsByUserId(@Param("userId") Integer userId);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.isActive = true AND fel.isMastered = false " +
         "AND fel.nextReviewTime <= :currentTime " +
         "ORDER BY fel.errorCount DESC, fel.lastErrorTime DESC")
  Page<FlashcardErrorList> findReviewCandidates(@Param("userId") Integer userId, 
                                                @Param("currentTime") Long currentTime, 
                                                Pageable pageable);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.userId = :userId " +
         "AND fel.flashcardId IN :flashcardIds AND fel.isActive = :isActive")
  List<FlashcardErrorList> findByUserIdAndFlashcardIdsAndIsActive(@Param("userId") Integer userId, 
                                                                  @Param("flashcardIds") List<Integer> flashcardIds, 
                                                                  @Param("isActive") Boolean isActive);
  
  @Query("UPDATE FlashcardErrorList fel SET fel.isMastered = true, fel.isActive = false " +
         "WHERE fel.userId = :userId AND fel.flashcardId IN :flashcardIds AND fel.isActive = true")
  @Modifying
  @Transactional
  void markMultipleAsMastered(@Param("userId") Integer userId, @Param("flashcardIds") List<Integer> flashcardIds);
  
  @Query("SELECT fel FROM FlashcardErrorList fel WHERE fel.id IN :errorListIds")
  List<FlashcardErrorList> findByIds(@Param("errorListIds") List<Integer> errorListIds);
}


package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FlashcardDeckRepository extends JpaRepository<FlashcardDeck, Integer> {
  Page<FlashcardDeck> findAll(Pageable pageable);

  Page<FlashcardDeck> findByStatus(FlashcardDeck.FlashcardDeckStatus status, Pageable pageable);

  boolean existsByName(String name);

  @Query("SELECT fd FROM FlashcardDeck fd WHERE fd.status = :status AND (fd.createdBy = :userId OR fd.isPublic = true)")
  Page<FlashcardDeck> findByCreatedByOrIsPublic(
      @Param("userId") Integer userId,
      @Param("status") FlashcardDeck.FlashcardDeckStatus status,
      Pageable pageable);

  @Query("SELECT new com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse(" +
         "fd.id, fd.name, fd.description, fd.isSystem, fd.topicId, fd.levelId, " +
         "fd.imageUrl, fd.cardCount, fd.isPublic, fd.progressBarColor, fd.isActiveSelection, " +
         "fd.status, u.id, u.username, u.fullName, u.avatarUrl) " +
         "FROM FlashcardDeck fd " +
         "LEFT JOIN User u ON fd.createdBy = u.id " +
         "WHERE fd.status = :status AND (fd.createdBy = :userId OR fd.isPublic = true)")
  Page<FlashcardDeckResponse> findWithUserInfo(
      @Param("userId") Integer userId,
      @Param("status") FlashcardDeck.FlashcardDeckStatus status,
      Pageable pageable);

  @Query("SELECT new com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse(" +
        "fd.id, fd.name, fd.description, fd.isSystem, fd.topicId, fd.levelId, " +
        "fd.imageUrl, fd.cardCount, fd.isPublic, fd.progressBarColor, fd.isActiveSelection, " +
        "fd.status, null, null,null , null) " +
        "FROM FlashcardDeck fd " +
        "WHERE fd.status = :status AND fd.isPublic = true")
  Page<FlashcardDeckResponse> findAllPublic(
        @Param("status") FlashcardDeck.FlashcardDeckStatus status,
        Pageable pageable);

  Page<FlashcardDeck> findAllByCreatedBy(Integer createdBy, Pageable pageable);

  @Query("SELECT CASE WHEN COUNT(fd) > 0 THEN true ELSE false END FROM FlashcardDeck fd WHERE fd.name = :name AND fd.createdBy = :createdBy AND fd.status != 'DRAFT'")
  boolean existsByNameAndCreatedBy(@Param("name") String name, @Param("createdBy") Integer createdBy);

  Optional<FlashcardDeck> findByNameAndCreatedByAndIsSystem(String name, Long createdBy, Boolean isSystem);

  @Modifying
  @Query("UPDATE FlashcardDeck fd SET fd.createdBy = :createdBy, fd.createdAt = :createdAt WHERE fd.id = :deckId")
  int updateCreatedByAndCreatedAt(@Param("deckId") Integer deckId, @Param("createdBy") Long createdBy, @Param("createdAt") Long createdAt);
} 
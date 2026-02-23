package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.FavoriteVocabulary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteVocabularyRepository extends JpaRepository<FavoriteVocabulary, Integer> {

  Optional<FavoriteVocabulary> findByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);

  @Query("SELECT fv.vocabularyId FROM FavoriteVocabulary fv WHERE fv.userId = :userId")
  List<Integer> findVocabularyIdsByUserId(@Param("userId") Integer userId);

  @Modifying
  @Query("DELETE FROM FavoriteVocabulary fv WHERE fv.userId = :userId AND fv.vocabularyId = :vocabularyId")
  void deleteByUserIdAndVocabularyId(@Param("userId") Integer userId, @Param("vocabularyId") Integer vocabularyId);

  boolean existsByUserIdAndVocabularyId(Integer userId, Integer vocabularyId);
}
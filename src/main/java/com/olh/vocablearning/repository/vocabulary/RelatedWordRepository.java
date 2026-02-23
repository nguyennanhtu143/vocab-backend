package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.RelatedWord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RelatedWordRepository extends JpaRepository<RelatedWord, Integer> {
  List<RelatedWord> findByVocabularyId(Integer vocabularyId);

  @Query("SELECT r.relatedWord FROM RelatedWord r WHERE r.vocabularyId = :vocabularyId")
  List<String> findRelatedWordsByVocabularyId(@Param("vocabularyId") Integer vocabularyId);
  
  @Modifying
  void deleteByVocabularyId(Integer vocabularyId);
}

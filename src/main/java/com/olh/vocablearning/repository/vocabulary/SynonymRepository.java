package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.Synonym;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SynonymRepository extends JpaRepository<Synonym, Long> {
  List<Synonym> findByVocabularyId(Integer vocabularyId);

  @Query("SELECT s.synonym FROM Synonym s WHERE s.vocabularyId = :vocabularyId")
  List<String> findSynonymsByVocabularyId(@Param("vocabularyId") Integer vocabularyId);
  
  @Modifying
  void deleteByVocabularyId(Integer vocabularyId);
}

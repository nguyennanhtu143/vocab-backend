package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.Antonym;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AntonymRepository extends JpaRepository<Antonym, Integer> {
  List<Antonym> findByVocabularyId(Integer vocabularyId);

  @Query("SELECT a.antonym FROM Antonym a WHERE a.vocabularyId = :vocabularyId")
  List<String> findAntonymsByVocabularyId(@Param("vocabularyId") Integer vocabularyId);

  @Modifying
  void deleteByVocabularyId(Integer vocabularyId);
}

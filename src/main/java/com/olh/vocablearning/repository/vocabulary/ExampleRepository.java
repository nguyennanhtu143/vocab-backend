package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.entity.vocabulary.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExampleRepository extends JpaRepository<Example, Integer> {
  List<Example> findByVocabularyId(Integer vocabularyId);

  @Query("SELECT new com.olh.vocablearning.dto.example.ExampleDTO(" +
        "e.id, e.exampleEnglish, e.exampleVietnamese, e.audioUrl, e.vocabularyId) " +
        "FROM Example e " +
        "WHERE e.vocabularyId = :vocabularyId")
  List<ExampleDTO> findExamplesByVocabularyId(@Param("vocabularyId") Integer vocabularyId);

  @Query("SELECT new com.olh.vocablearning.dto.example.ExampleDTO(" +
        "e.id, e.exampleEnglish, e.exampleVietnamese, e.audioUrl, e.vocabularyId) " +
        "FROM Example e " +
        "WHERE e.vocabularyId IN :vocabularyIds")
  List<ExampleDTO> findExamplesByVocabularyIds(@Param("vocabularyIds") List<Integer> vocabularyIds);

  @Modifying
  void deleteByVocabularyId(Integer vocabularyId);
}


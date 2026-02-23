package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.entity.vocabulary.Example;

import java.util.List;

public interface ExampleService {
  List<Example> getExamplesByVocabularyId(Integer vocabularyId);

  List<ExampleDTO> getVocabularyExamples(Integer vocabularyId);

  List<ExampleDTO> getVocabularyExamples(List<Integer> vocabularyIds);
  
  /**
   * Save multiple examples
   * @param examples the examples to save
   * @return the saved examples
   */
  List<Example> saveExamples(List<Example> examples);
  
  /**
   * Delete all examples associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}

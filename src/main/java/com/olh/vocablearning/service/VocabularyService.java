package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface VocabularyService {
  Optional<Vocabulary> findById(Integer id);

  Vocabulary findByIdOrThrowNotFoundException(Integer id);

  boolean existsById(Integer id);

  VocabularyResponse get(Integer vocabularyId, Long userId);

  PageResponse<VocabularyResponse> filter(VocabularyFilterRequest request);

  Map<String, Integer> saveVocabularies(List<Vocabulary> vocabularies);

  List<String> listVocabularyWord(Integer topicId);

  void removeTopicReference(Integer topicId);
  
  /**
   * Save a single vocabulary entity
   * @param vocabulary the vocabulary to save
   * @return the saved vocabulary
   */
  Vocabulary save(Vocabulary vocabulary);
  
  /**
   * Delete a vocabulary by ID
   * @param vocabularyId the vocabulary ID to delete
   */
  void delete(Integer vocabularyId);

  /**
   * Count the number of active vocabularies in the system
   * @return the number of active vocabularies
   */
  Long countActiveVocabularies();
}

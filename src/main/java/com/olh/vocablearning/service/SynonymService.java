package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.vocabulary.Synonym;

import java.util.List;

public interface SynonymService {
  List<Synonym> getSynonymsByVocabularyId(Integer vocabularyId);

  List<String> getVocabularySynonyms(Integer vocabularyId);
  
  /**
   * Save multiple synonyms
   * @param synonyms the synonyms to save
   * @return the saved synonyms
   */
  List<Synonym> saveSynonyms(List<Synonym> synonyms);
  
  /**
   * Delete all synonyms associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}

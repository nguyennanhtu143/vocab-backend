package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.vocabulary.Antonym;

import java.util.List;

public interface AntonymService {
  List<Antonym> getAntonymsByVocabularyId(Integer vocabularyId);

  List<String> getVocabularyAntonyms(Integer vocabularyId);
  
  /**
   * Save multiple antonyms
   * @param antonyms the antonyms to save
   * @return the saved antonyms
   */
  List<Antonym> saveAntonyms(List<Antonym> antonyms);
  
  /**
   * Delete all antonyms associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}


package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.vocabulary.RelatedWord;

import java.util.List;

public interface RelatedWordService {
  List<RelatedWord> getRelatedWordsByVocabularyId(Integer vocabularyId);

  List<String> getVocabularyRelatedWords(Integer vocabularyId);
  
  /**
   * Save multiple related words
   * @param relatedWords the related words to save
   * @return the saved related words
   */
  List<RelatedWord> saveRelatedWords(List<RelatedWord> relatedWords);
  
  /**
   * Delete all related words associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}
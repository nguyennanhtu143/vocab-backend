package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;

import java.util.List;

public interface VocabularyMeaningService {
  List<VocabularyMeaning> getMeaningsByVocabularyId(Integer vocabularyId);

  List<MeaningDTO> getVocabularyMeanings(Integer vocabularyId);

  List<MeaningDTO> getVocabularyMeanings(List<Integer> vocabularyIds);

  int saveMeanings(List<VocabularyMeaning> meanings);
  
  /**
   * Delete all meanings associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}

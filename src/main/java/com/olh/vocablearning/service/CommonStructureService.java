package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.entity.vocabulary.CommonStructure;

import java.util.List;

public interface CommonStructureService {
  List<CommonStructure> getStructuresByVocabularyId(Integer vocabularyId);

  List<CommonStructureDTO> getVocabularyStructures(Integer vocabularyId);
  
  /**
   * Save multiple common structures
   * @param commonStructures the common structures to save
   * @return the saved common structures
   */
  List<CommonStructure> saveCommonStructures(List<CommonStructure> commonStructures);
  
  /**
   * Delete all common structures associated with a vocabulary
   * @param vocabularyId the vocabulary ID
   */
  void deleteByVocabularyId(Integer vocabularyId);
}

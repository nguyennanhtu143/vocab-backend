package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.entity.vocabulary.CommonStructure;
import com.olh.vocablearning.repository.vocabulary.CommonStructureRepository;
import com.olh.vocablearning.service.CommonStructureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommonStructureServiceImpl implements CommonStructureService {

  private final CommonStructureRepository commonStructureRepository;

  @Override
  public List<CommonStructure> getStructuresByVocabularyId(Integer vocabularyId) {
    return commonStructureRepository.findByVocabularyId(vocabularyId);
  }

  @Override
  public List<CommonStructureDTO> getVocabularyStructures(Integer vocabularyId) {
    return commonStructureRepository.findStructuresByVocabularyId(vocabularyId);
  }
  
  @Override
  @Transactional
  public List<CommonStructure> saveCommonStructures(List<CommonStructure> commonStructures) {
    log.info("(saveCommonStructures) commonStructures size: {}", commonStructures != null ? commonStructures.size() : 0);
    
    if (commonStructures == null || commonStructures.isEmpty()) {
      return List.of();
    }
    
    return commonStructureRepository.saveAll(commonStructures);
  }
  
  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    log.info("(deleteByVocabularyId) vocabularyId: {}", vocabularyId);
    
    commonStructureRepository.deleteByVocabularyId(vocabularyId);
  }
}

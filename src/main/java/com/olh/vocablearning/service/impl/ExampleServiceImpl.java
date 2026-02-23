package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.example.ExampleDTO;
import com.olh.vocablearning.entity.vocabulary.Example;
import com.olh.vocablearning.repository.vocabulary.ExampleRepository;
import com.olh.vocablearning.service.ExampleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExampleServiceImpl implements ExampleService {

  private final ExampleRepository exampleRepository;

  @Override
  public List<Example> getExamplesByVocabularyId(Integer vocabularyId) {
    return exampleRepository.findByVocabularyId(vocabularyId);
  }

  @Override
  public List<ExampleDTO> getVocabularyExamples(Integer vocabularyId) {
    return exampleRepository.findExamplesByVocabularyId(vocabularyId);
  }

  @Override
  public List<ExampleDTO> getVocabularyExamples(List<Integer> vocabularyIds) {
    if (vocabularyIds == null || vocabularyIds.isEmpty()) {
      return List.of();
    }
    return exampleRepository.findExamplesByVocabularyIds(vocabularyIds);
  }
  
  @Override
  @Transactional
  public List<Example> saveExamples(List<Example> examples) {
    log.info("(saveExamples) examples size: {}", examples != null ? examples.size() : 0);
    
    if (examples == null || examples.isEmpty()) {
      return List.of();
    }
    
    return exampleRepository.saveAll(examples);
  }
  
  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    log.info("(deleteByVocabularyId) vocabularyId: {}", vocabularyId);
    
    exampleRepository.deleteByVocabularyId(vocabularyId);
  }
}
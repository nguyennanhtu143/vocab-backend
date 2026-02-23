package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.vocabulary.Antonym;
import com.olh.vocablearning.repository.vocabulary.AntonymRepository;
import com.olh.vocablearning.service.AntonymService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AntonymServiceImpl implements AntonymService {

  private final AntonymRepository antonymRepository;

  @Override
  public List<Antonym> getAntonymsByVocabularyId(Integer vocabularyId) {
    return antonymRepository.findByVocabularyId(vocabularyId);
  }

  @Override
  public List<String> getVocabularyAntonyms(Integer vocabularyId) {
    return antonymRepository.findAntonymsByVocabularyId(vocabularyId);
  }

  @Override
  @Transactional
  public List<Antonym> saveAntonyms(List<Antonym> antonyms) {
    log.info("(saveAntonyms) antonyms size: {}", antonyms != null ? antonyms.size() : 0);
    
    if (antonyms == null || antonyms.isEmpty()) {
      return List.of();
    }
    
    return antonymRepository.saveAll(antonyms);
  }

  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    log.info("(deleteByVocabularyId) vocabularyId: {}", vocabularyId);
    
    antonymRepository.deleteByVocabularyId(vocabularyId);
  }
}

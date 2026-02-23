package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.vocabulary.Synonym;
import com.olh.vocablearning.repository.vocabulary.SynonymRepository;
import com.olh.vocablearning.service.SynonymService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SynonymServiceImpl implements SynonymService {

  private final SynonymRepository synonymRepository;

  @Override
  public List<Synonym> getSynonymsByVocabularyId(Integer vocabularyId) {
    return synonymRepository.findByVocabularyId(vocabularyId);
  }

  @Override
  public List<String> getVocabularySynonyms(Integer vocabularyId) {
    return synonymRepository.findSynonymsByVocabularyId(vocabularyId);
  }
  
  @Override
  @Transactional
  public List<Synonym> saveSynonyms(List<Synonym> synonyms) {
    log.info("(saveSynonyms) synonyms size: {}", synonyms != null ? synonyms.size() : 0);
    
    if (synonyms == null || synonyms.isEmpty()) {
      return List.of();
    }
    
    return synonymRepository.saveAll(synonyms);
  }
  
  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    log.info("(deleteByVocabularyId) vocabularyId: {}", vocabularyId);
    
    synonymRepository.deleteByVocabularyId(vocabularyId);
  }
}

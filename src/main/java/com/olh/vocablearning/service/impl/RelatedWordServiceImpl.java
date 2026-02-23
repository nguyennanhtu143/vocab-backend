package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.vocabulary.RelatedWord;
import com.olh.vocablearning.repository.vocabulary.RelatedWordRepository;
import com.olh.vocablearning.service.RelatedWordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RelatedWordServiceImpl implements RelatedWordService {

  private final RelatedWordRepository relatedWordRepository;

  @Override
  public List<RelatedWord> getRelatedWordsByVocabularyId(Integer vocabularyId) {
    return relatedWordRepository.findByVocabularyId(vocabularyId);
  }

  @Override
  public List<String> getVocabularyRelatedWords(Integer vocabularyId) {
    return relatedWordRepository.findRelatedWordsByVocabularyId(vocabularyId);
  }
  
  @Override
  @Transactional
  public List<RelatedWord> saveRelatedWords(List<RelatedWord> relatedWords) {
    log.info("(saveRelatedWords) relatedWords size: {}", relatedWords != null ? relatedWords.size() : 0);
    
    if (relatedWords == null || relatedWords.isEmpty()) {
      return List.of();
    }
    
    return relatedWordRepository.saveAll(relatedWords);
  }
  
  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    log.info("(deleteByVocabularyId) vocabularyId: {}", vocabularyId);
    
    relatedWordRepository.deleteByVocabularyId(vocabularyId);
  }
}

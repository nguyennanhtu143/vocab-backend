package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;
import com.olh.vocablearning.repository.vocabulary.VocabularyMeaningRepository;
import com.olh.vocablearning.service.VocabularyMeaningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VocabularyMeaningServiceImpl implements VocabularyMeaningService {

  private final VocabularyMeaningRepository vocabularyMeaningRepository;

  @Override
  public List<VocabularyMeaning> getMeaningsByVocabularyId(Integer vocabularyId) {
    return vocabularyMeaningRepository.findAllByVocabularyIdWithWordType(vocabularyId);
  }

  @Override
  public List<MeaningDTO> getVocabularyMeanings(Integer vocabularyId) {
    return vocabularyMeaningRepository.findMeaningsByVocabularyId(vocabularyId);
  }

  @Override
  public List<MeaningDTO> getVocabularyMeanings(List<Integer> vocabularyIds) {
    if (vocabularyIds == null || vocabularyIds.isEmpty()) {
      return List.of();
    }

    return vocabularyMeaningRepository.findMeaningsByVocabularyIds(vocabularyIds);
  }

  @Override
  @Transactional
  public int saveMeanings(List<VocabularyMeaning> meanings) {
    if (meanings == null || meanings.isEmpty()) {
      return 0;
    }

    List<VocabularyMeaning> savedMeanings = vocabularyMeaningRepository.saveAll(meanings);
    return savedMeanings.size();
  }

  @Override
  @Transactional
  public void deleteByVocabularyId(Integer vocabularyId) {
    vocabularyMeaningRepository.deleteByVocabularyId(vocabularyId);
  }
}

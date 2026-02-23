package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.VocabularyFilterRequest;
import com.olh.vocablearning.dto.response.VocabularyResponse;
import com.olh.vocablearning.entity.vocabulary.Vocabulary;
import com.olh.vocablearning.exception.VocabularyNotFoundException;
import com.olh.vocablearning.repository.vocabulary.VocabularyRepository;
import com.olh.vocablearning.service.VocabularyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.olh.vocablearning.constants.VocabularyConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VocabularyServiceImpl implements VocabularyService {

  private final VocabularyRepository vocabularyRepository;


  @Override
  public Optional<Vocabulary> findById(Integer id) {
    log.info("(findById) id: {}", id);
    return vocabularyRepository.findById(id);
  }

  @Override
  public Vocabulary findByIdOrThrowNotFoundException(Integer id) {
    log.info("(findByIdOrThrowNotFoundException) id: {}", id);
    return findById(id)
          .orElseThrow(() -> {
            log.error("(findByIdOrThrowNotFoundException) not found vocabulary with id: {}", id);
            return new VocabularyNotFoundException();
          });
  }

  @Override
  public boolean existsById(Integer id) {
    log.info("(existsById) id: {}", id);
    return vocabularyRepository.existsById(id);
  }

  @Override
  public VocabularyResponse get(Integer vocabularyId, Long userId) {
    log.info("(getVocabularyDetail) vocabularyId: {}, userId: {}", vocabularyId, userId);

    return vocabularyRepository.findDetailById(vocabularyId, userId)
          .orElseThrow(VocabularyNotFoundException::new);
  }

  @Override
  public PageResponse<VocabularyResponse> filter(VocabularyFilterRequest request) {
    log.info("(filterVocabularies) request: {}", request);

    Sort sort = determineSort(request.getSort());

    PageRequest pageRequest = PageRequest.of(
          request.getPage() - 1,
          request.getSize(),
          sort
    );

    Page<VocabularyResponse> vocabularyListDTOS = vocabularyRepository.filter(request, pageRequest);

    return PageResponse.of(
          vocabularyListDTOS.getContent(),
          (int) vocabularyListDTOS.getTotalElements(),
          vocabularyListDTOS.getNumber() + 1,
          vocabularyListDTOS.getSize(),
          vocabularyListDTOS.getTotalPages()
    );
  }

  @Override
  public Map<String, Integer> saveVocabularies(List<Vocabulary> vocabularies) {
    if (vocabularies == null || vocabularies.isEmpty()) {
      return Map.of();
    }

    List<Vocabulary> savedVocabularies = vocabularyRepository.saveAll(vocabularies);
    Map<String, Integer> vocabMap = new HashMap<>();

    for (Vocabulary vocab : savedVocabularies) {
      String key = generateVocabularyKey(vocab);
      vocabMap.put(key, vocab.getId());
    }

    return vocabMap;
  }

  @Override
  public List<String> listVocabularyWord(Integer topicId) {
    log.info("(listVocabularyWord) topicId: {}", topicId);

    return vocabularyRepository.findVocabularyWordByTopicId(topicId);
  }

  @Override
  @Transactional
  public void removeTopicReference(Integer topicId) {
    log.info("(removeTopicReference) topicId: {}", topicId);

    vocabularyRepository.removeTopicReference(topicId);
  }

  @Override
  @Transactional
  public Vocabulary save(Vocabulary vocabulary) {
    log.info("(save) vocabulary: {}", vocabulary);
    
    return vocabularyRepository.save(vocabulary);
  }
  
  @Override
  @Transactional
  public void delete(Integer vocabularyId) {
    log.info("(delete) vocabularyId: {}", vocabularyId);
    
    vocabularyRepository.deleteById(vocabularyId);
  }

  private Sort determineSort(String sortParam) {
    if (sortParam == null) {
      return Sort.by(Sort.Direction.ASC, SORT_ASC_AND_DESC_FIELD);
    }

    return switch (sortParam) {
      case SORT_DESC -> Sort.by(Sort.Direction.DESC, SORT_ASC_AND_DESC_FIELD);
      case SORT_LATEST -> Sort.by(Sort.Direction.DESC, SORT_LATEST_AND_DESC_FIELD);
      default -> Sort.by(Sort.Direction.ASC, SORT_ASC_AND_DESC_FIELD);
    };
  }

  private String generateVocabularyKey(Vocabulary vocabulary) {
    return vocabulary.getWord().toLowerCase() + "-" + vocabulary.getTopicId();
  }

  @Override
  public Long countActiveVocabularies() {
    log.info("(countActiveVocabularies) Counting active vocabularies");
    return vocabularyRepository.countActiveVocabularies();
  }
}
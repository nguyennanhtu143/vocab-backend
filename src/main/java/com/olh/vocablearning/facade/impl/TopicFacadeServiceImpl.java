package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.facade.TopicFacadeService;
import com.olh.vocablearning.service.TopicService;
import com.olh.vocablearning.service.VocabularyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicFacadeServiceImpl implements TopicFacadeService {
  private final TopicService topicService;
  private final VocabularyService vocabularyService;

  @Override
  public TopicResponse detail(Integer id) {
    TopicResponse topicResponse = topicService.detail(id);

    topicResponse.setVocabularies(
          vocabularyService.listVocabularyWord(id)
    );

    return topicResponse;
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    log.info("(delete) id: {}", id);

    topicService.delete(id);
    vocabularyService.removeTopicReference(id);
  }
}

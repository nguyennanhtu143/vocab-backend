package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.response.topic.TopicResponse;

public interface TopicFacadeService {
  TopicResponse detail(Integer id);

  void delete(Integer id);
}

package com.olh.vocablearning.mapper;

import com.olh.vocablearning.dto.request.topic.TopicRequest;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.entity.topic.Topic;

import java.util.List;

public interface TopicMapper {
  TopicResponse toResponse(Topic topic);

  List<TopicResponse> toResponse(List<Topic> topic);

  Topic toDTO(TopicRequest request);

  void update(TopicRequest request, Topic topic);
}

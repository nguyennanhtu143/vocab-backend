package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.topic.TopicFilterRequest;
import com.olh.vocablearning.dto.request.topic.TopicRequest;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.dto.topic.TopicDTO;
import com.olh.vocablearning.entity.topic.Topic;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface TopicService {
  Optional<Topic> findById(Integer id);

  List<Topic> save(List<Topic> topics);

  Map<String, Integer> findTopicsByNames(List<String> names);

  PageResponse<TopicResponse> getActiveTopics();

  TopicResponse create(TopicRequest request);

  TopicResponse update(Integer id, TopicRequest request);

  void delete(Integer id);

  TopicResponse detail(Integer id);

  PageResponse<TopicResponse> filter(TopicFilterRequest request);

  List<TopicDTO> getAllTopics();
}

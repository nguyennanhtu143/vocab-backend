package com.olh.vocablearning.mapper.impl;

import com.olh.vocablearning.dto.request.topic.TopicRequest;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.mapper.TopicMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TopicMapperImpl implements TopicMapper {
  @Override
  public TopicResponse toResponse(Topic topic) {
    if (topic == null) {
      return null;
    }

    return TopicResponse.builder()
          .id(topic.getId())
          .name(topic.getName())
          .description(topic.getDescription())
          .imageUrl(topic.getImageUrl())
          .orderIndex(topic.getOrderIndex())
          .isActive(topic.getIsActive())
          .updatedAt(topic.getLastUpdatedAt())
          .updatedBy(topic.getLastUpdatedBy())
          .build();
  }

  @Override
  public List<TopicResponse> toResponse(List<Topic> topics) {
    if (topics == null) {
      return Collections.emptyList();
    }

    return topics.stream()
          .map(this::toResponse)
          .collect(Collectors.toList());
  }

  @Override
  public Topic toDTO(TopicRequest request) {
    if (request == null) {
      return null;
    }

    Topic topic = new Topic();
    topic.setName(request.getName());
    topic.setDescription(request.getDescription());
    topic.setImageUrl(request.getImageUrl());
    topic.setOrderIndex(request.getOrderIndex());
    topic.setIsActive(request.getIsActive());

    return topic;
  }

  @Override
  public void update(TopicRequest request, Topic topic) {
    if (request == null) {
      return;
    }

    topic.setName(request.getName());
    topic.setDescription(request.getDescription());

    if (request.getImageUrl() != null) {
      topic.setImageUrl(request.getImageUrl());
    }

    if (request.getOrderIndex() != null) {
      topic.setOrderIndex(request.getOrderIndex());
    }

    if (request.getIsActive() != null) {
      topic.setIsActive(request.getIsActive());
    }
  }
}

package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.topic.TopicFilterRequest;
import com.olh.vocablearning.dto.request.topic.TopicRequest;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.dto.topic.TopicDTO;
import com.olh.vocablearning.entity.topic.Topic;
import com.olh.vocablearning.exception.base.NotFoundException;
import com.olh.vocablearning.mapper.TopicMapper;
import com.olh.vocablearning.repository.topic.TopicRepository;
import com.olh.vocablearning.service.TopicService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {
  private final TopicRepository topicRepository;
  private final TopicMapper topicMapper;

  @Override
  public Optional<Topic> findById(Integer id) {
    return topicRepository.findById(id);
  }

  @Override
  public List<Topic> save(List<Topic> topics) {
    if (topics == null || topics.isEmpty()) {
      return List.of();
    }

    return topicRepository.saveAll(topics);
  }

  @Override
  public Map<String, Integer> findTopicsByNames(List<String> names) {
    if (names == null || names.isEmpty()) {
      return Map.of();
    }

    List<Topic> topics = topicRepository.findByNameIn(names);
    Map<String, Integer> topicMap = new HashMap<>();

    for (Topic topic : topics) {
      topicMap.put(topic.getName().toLowerCase(), topic.getId());
    }

    return topicMap;
  }

  public PageResponse<TopicResponse> getActiveTopics() {
    log.info("(findActiveTopicsWithWordCount) - Start");

    List<TopicResponse> topics = topicRepository.findActiveTopicsWithWordCount();

    return PageResponse.of(topics, topics.size());
  }


  @Override
  @Transactional
  public TopicResponse create(TopicRequest request) {
    log.info("(create) request: {}", request);

    Topic topic = topicMapper.toDTO(request);

    Topic savedTopic = topicRepository.save(topic);

    return topicMapper.toResponse(savedTopic);
  }

  @Override
  @Transactional
  public TopicResponse update(Integer id, TopicRequest request) {
    Topic topic = topicRepository.findById(id)
          .orElseThrow(() -> new NotFoundException("Topic not found"));

    topicMapper.update(request, topic);

    Topic updatedTopic = topicRepository.save(topic);

    return topicMapper.toResponse(updatedTopic);
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    log.info("(delete) id: {}", id);

    Topic topic = topicRepository.findById(id)
          .orElseThrow(() -> new NotFoundException("Topic not found"));

    topicRepository.delete(topic);
  }

  @Override
  public TopicResponse detail(Integer id) {
    log.info("(detail) id: {}", id);

    return topicRepository.findByIdWithWordCount(id)
          .orElseThrow(() -> new NotFoundException("Topic not found"));
  }

  @Override
  public PageResponse<TopicResponse> filter(TopicFilterRequest request) {
    log.info("(filter)request: {}", request);

    Pageable pageable = PageRequest.of(
          request.getPage() - 1,
          request.getSize(),
          Sort.by("orderIndex").ascending()
    );

    Page<TopicResponse> topicPage = topicRepository.filter(request.getKeyword(), pageable);

    return PageResponse.of(
          topicPage.getContent(),
          (int) topicPage.getTotalElements(),
          topicPage.getNumber() + 1,
          topicPage.getSize(),
          topicPage.getTotalPages()
    );
  }

  @Override
  public List<TopicDTO> getAllTopics() {
    log.info("(getAllTopics) - Start");
    
    List<Topic> topics = topicRepository.findAllByIsActive(true);
    
    return topics.stream()
          .map(topic -> TopicDTO.of(topic.getId(), topic.getName()))
          .toList();
  }
}

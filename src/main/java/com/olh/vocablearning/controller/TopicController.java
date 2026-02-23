package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.topic.TopicFilterRequest;
import com.olh.vocablearning.dto.request.topic.TopicRequest;
import com.olh.vocablearning.dto.response.topic.TopicResponse;
import com.olh.vocablearning.dto.topic.TopicDTO;
import com.olh.vocablearning.facade.TopicFacadeService;
import com.olh.vocablearning.service.TopicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/topics")
@RequiredArgsConstructor
public class TopicController {
  private final TopicService topicService;
  private final TopicFacadeService topicFacadeService;

  @GetMapping
  public GeneralResponse<PageResponse<TopicResponse>> getActiveTopics() {
    log.info("(getActiveTopics) - Start");

    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicService.getActiveTopics()
    );
  }

  @PostMapping
  public GeneralResponse<TopicResponse> create(
        @RequestBody TopicRequest request
  ) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicService.create(request)
    );
  }

  @PutMapping("{id}")
  public GeneralResponse<TopicResponse> update(
        @PathVariable Integer id,
        @RequestBody TopicRequest request
  ) {
    log.info("(update) id:{}, request: {}", id, request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicService.update(id, request)
    );
  }

  @DeleteMapping("/{id}")
  public GeneralResponse<Void> delete(@PathVariable Integer id) {
    log.info("(delete) id: {}", id);

    topicFacadeService.delete(id);

    return GeneralResponse.ofSuccess(
          SUCCESS
    );
  }

  @GetMapping("/{id}")
  public GeneralResponse<TopicResponse> detail(@PathVariable Integer id) {
    log.info("(detail) id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicFacadeService.detail(id)
    );
  }

  @PostMapping("filter")
  public GeneralResponse<PageResponse<TopicResponse>> filter(
        @RequestBody TopicFilterRequest request
  ) {
    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicService.filter(request)
    );
  }

  @GetMapping("/list")
  public GeneralResponse<List<TopicDTO>> getAllTopics() {
    log.info("(getAllTopics) - Start");

    return GeneralResponse.ofSuccess(
          SUCCESS,
          topicService.getAllTopics()
    );
  }
} 
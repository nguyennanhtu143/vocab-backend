package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.LevelResponse;
import com.olh.vocablearning.service.LevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
public class LevelController {
  private final LevelService levelService;

  @GetMapping
  public GeneralResponse<PageResponse<LevelResponse>> getLevels() {
    log.info("(getLevels) - Start");

    return GeneralResponse.ofSuccess(
          SUCCESS,
          levelService.findAllWithWordCount()
    );
  }
} 
package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.response.WordTypeResponse;
import com.olh.vocablearning.service.WordTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/word-types")
@RequiredArgsConstructor
public class WordTypeController {
  private final WordTypeService wordTypeService;

  @GetMapping
  public GeneralResponse<PageResponse<WordTypeResponse>> getWordTypes() {
    log.info("(getWordTypes) - Start");

    return GeneralResponse.ofSuccess(
          SUCCESS,
          wordTypeService.findAllWordTypes()
    );
  }
} 
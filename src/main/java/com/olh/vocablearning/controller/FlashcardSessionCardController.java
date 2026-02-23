package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSessionCardRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardSessionCardResponse;
import com.olh.vocablearning.facade.FlashcardSessionCardFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-session-cards")
@RequiredArgsConstructor
public class FlashcardSessionCardController {

  private final FlashcardSessionCardFacadeService flashcardSessionCardFacadeService;

  @PostMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSessionCardResponse> create(
        @Valid @RequestBody CreateFlashcardSessionCardRequest request) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionCardFacadeService.create(request));
  }

  @PostMapping("/batch")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardSessionCardResponse>> createBatch(
        @Valid @RequestBody List<CreateFlashcardSessionCardRequest> requests) {
    log.info("(createBatch) requests size: {}", requests.size());

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionCardFacadeService.createBatch(requests));
  }

  @GetMapping("/session/{sessionId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardSessionCardResponse>> findBySessionId(
        @PathVariable Integer sessionId,
        Pageable pageable) {
    log.info("(findBySessionId) sessionId: {}, pageable: {}", sessionId, pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionCardFacadeService.findBySessionId(sessionId, pageable));
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardSessionCardResponse> findById(
        @PathVariable Integer id) {
    log.info("(findById) id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardSessionCardFacadeService.findById(id));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> delete(
        @PathVariable Integer id) {
    log.info("(delete) id: {}", id);

    flashcardSessionCardFacadeService.delete(id);

    return GeneralResponse.ofSuccess(SUCCESS);
  }
} 
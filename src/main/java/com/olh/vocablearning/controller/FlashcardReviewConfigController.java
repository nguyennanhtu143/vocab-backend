package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.dto.response.flashcard.FlashcardReviewConfigResponse;
import com.olh.vocablearning.facade.FlashcardReviewConfigFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-review-config")
@RequiredArgsConstructor
public class FlashcardReviewConfigController {

  private final FlashcardReviewConfigFacadeService flashcardReviewConfigFacadeService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public GeneralResponse<FlashcardReviewConfigResponse> create(
        @Valid @RequestBody CreateFlashcardReviewConfigRequest request) {
    log.info("(create) request: {}", request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardReviewConfigFacadeService.create(request)
    );
  }

  @PutMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardReviewConfigResponse> update(
        @PathVariable Integer id,
        @Valid @RequestBody CreateFlashcardReviewConfigRequest request) {
    log.info("(update) id: {}, request: {}", id, request);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardReviewConfigFacadeService.update(id, request)
    );
  }

  @GetMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardReviewConfigResponse> findById(@PathVariable Integer id) {
    log.info("(findById) id: {}", id);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardReviewConfigFacadeService.findById(id)
    );
  }

  @GetMapping("/user/{userId}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardReviewConfigResponse> findByUserId(@PathVariable Integer userId) {
    log.info("(findByUserId) userId: {}", userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardReviewConfigFacadeService.findByUserId(userId)
    );
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> delete(@PathVariable Integer id) {
    log.info("(delete) id: {}", id);

    flashcardReviewConfigFacadeService.delete(id);

    return GeneralResponse.ofSuccess(SUCCESS, null);
  }
}

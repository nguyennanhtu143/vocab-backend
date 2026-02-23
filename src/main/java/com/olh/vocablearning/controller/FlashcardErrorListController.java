package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.service.FlashcardErrorListService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;
import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-errors")
@RequiredArgsConstructor
public class FlashcardErrorListController {

  private final FlashcardErrorListService flashcardErrorListService;

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardErrorListResponse>> getMyErrors() {
    Integer userId = getCurrentUserId();
    log.info("(getMyErrors) Getting errors for user {}", userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardErrorListService.getErrorsForUser(userId));
  }

  @GetMapping("/paginated")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Page<FlashcardErrorListResponse>> getMyErrorsPaginated(Pageable pageable) {
    Integer userId = getCurrentUserId();
    log.info("(getMyErrorsPaginated) Getting paginated errors for user {} with pageable {}", userId, pageable);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardErrorListService.getErrorsForUser(userId, pageable));
  }

  @GetMapping("/review")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardErrorListResponse>> getCardsForReview(
        @RequestParam(defaultValue = "15") int maxCards) {
    Integer userId = getCurrentUserId();
    log.info("(getCardsForReview) Getting {} cards for review for user {}", maxCards, userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardErrorListService.getCardsForReview(userId, maxCards));
  }

  @GetMapping("/deck/{deckId}/review")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardErrorListResponse>> getCardsForDeckReview(
        @PathVariable Integer deckId,
        @RequestParam(defaultValue = "15") int maxCards) {
    Integer userId = getCurrentUserId();
    log.info("(getCardsForDeckReview) Getting {} cards for deck {} review for user {}", maxCards, deckId, userId);

    return GeneralResponse.ofSuccess(
          SUCCESS,
          flashcardErrorListService.getCardsForDeckReview(userId, deckId, maxCards));
  }

  @PutMapping("/{errorId}/mastered")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> markAsMastered(@PathVariable Integer errorId) {
    Integer userId = getCurrentUserId();
    log.info("(markAsMastered) Marking error {} as mastered for user {}", errorId, userId);

    // Get the error to find the flashcard ID
    var errorList = flashcardErrorListService.findById(errorId);
    flashcardErrorListService.markAsMastered(userId, errorList.getFlashcardId());

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @PutMapping("/{errorId}/review-result")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> updateReviewResult(
        @PathVariable Integer errorId,
        @RequestParam boolean isCorrect) {
    Integer userId = getCurrentUserId();
    log.info("(updateReviewResult) Updating review result for error {} with result {} for user {}", 
             errorId, isCorrect, userId);

    flashcardErrorListService.updateReviewSchedule(errorId, isCorrect);

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @GetMapping("/statistics")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<ErrorStatistics> getMyErrorStatistics() {
    Integer userId = getCurrentUserId();
    log.info("(getMyErrorStatistics) Getting error statistics for user {}", userId);

    Long totalErrors = flashcardErrorListService.countActiveErrors(userId);
    List<FlashcardErrorListResponse> reviewCards = flashcardErrorListService.getCardsForReview(userId, 100);
    
    ErrorStatistics stats = new ErrorStatistics(
        totalErrors,
        (long) reviewCards.size(),
        reviewCards.stream().mapToInt(card -> card.getErrorCount()).sum()
    );

    return GeneralResponse.ofSuccess(SUCCESS, stats);
  }

  // Statistics response class
  public static class ErrorStatistics {
    private Long totalActiveErrors;
    private Long cardsNeedingReview;
    private Integer totalErrorCount;

    public ErrorStatistics(Long totalActiveErrors, Long cardsNeedingReview, Integer totalErrorCount) {
      this.totalActiveErrors = totalActiveErrors;
      this.cardsNeedingReview = cardsNeedingReview;
      this.totalErrorCount = totalErrorCount;
    }

    // Getters
    public Long getTotalActiveErrors() { return totalActiveErrors; }
    public Long getCardsNeedingReview() { return cardsNeedingReview; }
    public Integer getTotalErrorCount() { return totalErrorCount; }
  }
}


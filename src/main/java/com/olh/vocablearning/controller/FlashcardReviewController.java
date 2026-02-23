package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.service.FlashcardReviewDeckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;
import static com.olh.vocablearning.utils.AuthUtils.getCurrentUserId;

@Slf4j
@RestController
@RequestMapping("/api/v1/flashcard-review")
@RequiredArgsConstructor
public class FlashcardReviewController {

  private final FlashcardReviewDeckService flashcardReviewDeckService;

  @PostMapping("/daily-deck")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardDeckResponse> createDailyReviewDeck(
        @RequestParam(defaultValue = "15") Integer maxCards) {
    Integer userId = getCurrentUserId();
    log.info("(createDailyReviewDeck) Creating daily review deck for user {} with max {} cards", userId, maxCards);

    // Validate maxCards range
    maxCards = Math.max(10, Math.min(20, maxCards));

    FlashcardDeckResponse deck = flashcardReviewDeckService.createDailyReviewDeck(userId, maxCards);

    if (deck == null) {
      return GeneralResponse.ofCreated("No cards need review today", null);
    }

    return GeneralResponse.ofSuccess(SUCCESS, deck);
  }

  @PostMapping("/weekly-deck")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardDeckResponse> createWeeklyReviewDeck(
        @RequestParam(defaultValue = "20") Integer maxCards) {
    Integer userId = getCurrentUserId();
    log.info("(createWeeklyReviewDeck) Creating weekly review deck for user {} with max {} cards", userId, maxCards);

    // Validate maxCards range for weekly review (can be slightly higher)
    maxCards = Math.max(10, Math.min(30, maxCards));

    FlashcardDeckResponse deck = flashcardReviewDeckService.createWeeklyReviewDeck(userId, maxCards);

    if (deck == null) {
      return GeneralResponse.ofCreated("No cards available for weekly review", null);
    }

    return GeneralResponse.ofSuccess(SUCCESS, deck);
  }

  @GetMapping("/cards-needing-review")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<List<FlashcardErrorListResponse>> getCardsNeedingReview(
        @RequestParam(defaultValue = "15") Integer maxCards) {
    Integer userId = getCurrentUserId();
    log.info("(getCardsNeedingReview) Getting cards needing review for user {} with max {} cards", userId, maxCards);

    List<FlashcardErrorListResponse> cards = flashcardReviewDeckService.getCardsNeedingReview(userId, maxCards);

    return GeneralResponse.ofSuccess(SUCCESS, cards);
  }

  @GetMapping("/config")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardReviewDeckService.ReviewDeckConfig> getReviewConfig() {
    Integer userId = getCurrentUserId();
    log.info("(getReviewConfig) Getting review config for user {}", userId);

    FlashcardReviewDeckService.ReviewDeckConfig config = flashcardReviewDeckService.getUserReviewConfig(userId);

    return GeneralResponse.ofSuccess(SUCCESS, config);
  }

  @PutMapping("/config")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Void> updateReviewConfig(
        @RequestBody FlashcardReviewDeckService.ReviewDeckConfig config) {
    Integer userId = getCurrentUserId();
    log.info("(updateReviewConfig) Updating review config for user {}: {}", userId, config);

    // Validate config
    if (config.getMaxCardsPerDay() != null) {
      config.setMaxCardsPerDay(Math.max(10, Math.min(20, config.getMaxCardsPerDay())));
    }
    if (config.getMinCardsPerDay() != null) {
      config.setMinCardsPerDay(Math.max(5, Math.min(15, config.getMinCardsPerDay())));
    }

    flashcardReviewDeckService.updateUserReviewConfig(userId, config);

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @GetMapping("/today-deck")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<FlashcardDeckResponse> getTodayReviewDeck() {
    Integer userId = getCurrentUserId();
    log.info("(getTodayReviewDeck) Getting today's review deck for user {}", userId);

    var deck = flashcardReviewDeckService.findTodayReviewDeck(userId);

    if (deck == null) {
      return GeneralResponse.ofCreated("No review deck created for today", null);
    }

    FlashcardDeckResponse response = FlashcardDeckResponse.builder()
          .id(deck.getId())
          .name(deck.getName())
          .description(deck.getDescription())
          .isSystem(deck.getIsSystem())
          .topicId(deck.getTopicId())
          .levelId(deck.getLevelId())
          .imageUrl(deck.getImageUrl())
          .cardCount(deck.getCardCount())
          .isPublic(deck.getIsPublic())
          .progressBarColor(deck.getProgressBarColor())
          .isActiveSelection(deck.getIsActiveSelection())
          .status(deck.getStatus())
          .build();

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }
}

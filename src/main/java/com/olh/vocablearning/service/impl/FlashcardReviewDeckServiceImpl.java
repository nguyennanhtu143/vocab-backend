package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.entity.flashcard.Flashcard;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;
import com.olh.vocablearning.repository.FlashcardDeckRepository;
import com.olh.vocablearning.repository.FlashcardRepository;
import com.olh.vocablearning.repository.FlashcardReviewConfigRepository;
import com.olh.vocablearning.service.FlashcardErrorListService;
import com.olh.vocablearning.service.FlashcardReviewDeckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardReviewDeckServiceImpl implements FlashcardReviewDeckService {

  private final FlashcardErrorListService flashcardErrorListService;
  private final FlashcardDeckRepository flashcardDeckRepository;
  private final FlashcardRepository flashcardRepository;
  private final FlashcardReviewConfigRepository flashcardReviewConfigRepository;

  @Override
  @Transactional
  public FlashcardDeckResponse createDailyReviewDeck(Integer userId, Integer maxCards) {
    log.info("(createDailyReviewDeck) Creating daily review deck for user {} with max {} cards", userId, maxCards);

    // Check if today's review deck already exists
    FlashcardDeck existingDeck = findTodayReviewDeck(userId);
    if (existingDeck != null) {
      log.info("(createDailyReviewDeck) Today's review deck already exists for user {}", userId);
      return convertToResponse(existingDeck);
    }

    // Get cards that need review
    List<FlashcardErrorListResponse> reviewCards = getCardsNeedingReview(userId, maxCards);
    
    if (reviewCards.isEmpty()) {
      log.info("(createDailyReviewDeck) No cards need review for user {}", userId);
      return null;
    }

    // Create review deck
    String deckName = "Daily Review - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    return createReviewDeckFromErrors(userId, deckName, reviewCards);
  }

  @Override
  @Transactional
  public FlashcardDeckResponse createWeeklyReviewDeck(Integer userId, Integer maxCards) {
    log.info("(createWeeklyReviewDeck) Creating weekly review deck for user {} with max {} cards", userId, maxCards);

    // Get cards for weekly review (more comprehensive)
    List<FlashcardErrorListResponse> reviewCards = flashcardErrorListService.getCardsForReview(userId, maxCards);
    
    if (reviewCards.isEmpty()) {
      log.info("(createWeeklyReviewDeck) No cards available for weekly review for user {}", userId);
      return null;
    }

    // Create weekly review deck
    String deckName = "Weekly Review - Week " + LocalDate.now().format(DateTimeFormatter.ofPattern("'W'w yyyy"));
    return createReviewDeckFromErrors(userId, deckName, reviewCards);
  }

  @Override
  public List<FlashcardErrorListResponse> getCardsNeedingReview(Integer userId, Integer maxCards) {
    log.info("(getCardsNeedingReview) Getting cards needing review for user {} with max {} cards", userId, maxCards);
    
    return flashcardErrorListService.getCardsForReview(userId, maxCards);
  }

  @Override
  @Transactional
  public FlashcardDeckResponse createReviewDeckFromErrors(Integer userId, String deckName, List<FlashcardErrorListResponse> errorCards) {
    log.info("(createReviewDeckFromErrors) Creating review deck '{}' for user {} with {} cards", deckName, userId, errorCards.size());

    // Create the review deck
    FlashcardDeck reviewDeck = FlashcardDeck.builder()
        .name(deckName)
        .description("Auto-generated review deck based on your learning mistakes")
        .isSystem(true)
        .isPublic(false)
        .cardCount(errorCards.size())
        .progressBarColor("orange") // Orange color for review decks
        .status(FlashcardDeck.FlashcardDeckStatus.ACTIVE)
        .build();

    // Save the deck first to get ID, then update createdBy to bypass audit
    reviewDeck = flashcardDeckRepository.save(reviewDeck);
    
    // Update createdBy and createdAt using custom repository method to bypass audit
    flashcardDeckRepository.updateCreatedByAndCreatedAt(
        reviewDeck.getId(), 
        userId.longValue(), 
        System.currentTimeMillis()
    );
    
    // Reload the entity to get updated values
    reviewDeck = flashcardDeckRepository.findById(reviewDeck.getId()).orElse(reviewDeck);

    // Create flashcards for each error card
    for (int i = 0; i < errorCards.size(); i++) {
      FlashcardErrorListResponse errorCard = errorCards.get(i);

      Optional<Flashcard> optionalFlashcard = flashcardRepository.findById(errorCard.getFlashcardId());
      if (optionalFlashcard.isEmpty()) {
        continue;
      }

      Flashcard flashcard = optionalFlashcard.get();

      Flashcard newFlashcard = Flashcard.builder()
            .deckId(reviewDeck.getId())
            .customFront(flashcard.getCustomFront())
            .customBack(flashcard.getCustomBack())
            .customExample(flashcard.getCustomExample())
            .orderIndex(i)
            .isActive(true)
            .note("Review card - Error count: " + errorCard.getErrorCount())
            .build();

      flashcardRepository.save(newFlashcard);
    }

    return convertToResponse(reviewDeck);
  }

  @Override
  public FlashcardDeck findTodayReviewDeck(Integer userId) {
    log.info("(findTodayReviewDeck) Finding today's review deck for user {}", userId);
    
    String todayDeckName = "Daily Review - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    
    Optional<FlashcardDeck> deck = flashcardDeckRepository.findByNameAndCreatedByAndIsSystem(
        todayDeckName, userId.longValue(), true);
    
    return deck.orElse(null);
  }

  @Override
  public ReviewDeckConfig getUserReviewConfig(Integer userId) {
    log.info("(getUserReviewConfig) Getting review config for user {}", userId);
    
    try {
      Optional<FlashcardReviewConfig> configOpt = flashcardReviewConfigRepository.findByUserId(userId);
      if (configOpt.isPresent()) {
        FlashcardReviewConfig config = configOpt.get();
        return new ReviewDeckConfig(
            config.getMaxCardsPerDay(),
            config.getMinCardsPerDay(),
            config.getEnableDailyReview(),
            config.getEnableWeeklyReview(),
            config.getReviewTime(),
            config.getDailyReviewCron(),
            config.getWeeklyReviewCron()
        );
      }
    } catch (Exception e) {
      log.warn("(getUserReviewConfig) Error getting config for user {}, using default: {}", userId, e.getMessage());
    }
    
    // Return default config if no config found or error occurred
    return new ReviewDeckConfig(15, 10, true, true, "09:00", "0 0 9 * * ?", "0 0 9 * * MON");
  }

  @Override
  @Transactional
  public void updateUserReviewConfig(Integer userId, ReviewDeckConfig config) {
    log.info("(updateUserReviewConfig) Updating review config for user {}: {}", userId, config);
    
    try {
      Optional<FlashcardReviewConfig> existingConfigOpt = flashcardReviewConfigRepository.findByUserId(userId);
      FlashcardReviewConfig reviewConfig;
      
      if (existingConfigOpt.isPresent()) {
        reviewConfig = existingConfigOpt.get();
        reviewConfig.setMaxCardsPerDay(config.getMaxCardsPerDay());
        reviewConfig.setMinCardsPerDay(config.getMinCardsPerDay());
        reviewConfig.setEnableDailyReview(config.getEnableDailyReview());
        reviewConfig.setEnableWeeklyReview(config.getEnableWeeklyReview());
        reviewConfig.setReviewTime(config.getReviewTime());
        reviewConfig.setDailyReviewCron(config.getDailyReviewCron());
        reviewConfig.setWeeklyReviewCron(config.getWeeklyReviewCron());
        reviewConfig.setLastUpdatedBy(userId.longValue());
      } else {
        reviewConfig = FlashcardReviewConfig.builder()
            .userId(userId)
            .maxCardsPerDay(config.getMaxCardsPerDay())
            .minCardsPerDay(config.getMinCardsPerDay())
            .enableDailyReview(config.getEnableDailyReview())
            .enableWeeklyReview(config.getEnableWeeklyReview())
            .reviewTime(config.getReviewTime())
            .dailyReviewCron(config.getDailyReviewCron())
            .weeklyReviewCron(config.getWeeklyReviewCron())
            .isActive(true)
            .build();
        reviewConfig.setCreatedBy(userId.longValue());
      }
      
      flashcardReviewConfigRepository.save(reviewConfig);
      log.info("(updateUserReviewConfig) Successfully updated review config for user {}", userId);
    } catch (Exception e) {
      log.error("(updateUserReviewConfig) Error updating review config for user {}: {}", userId, e.getMessage(), e);
      throw new RuntimeException("Failed to update review config", e);
    }
  }

  private FlashcardDeckResponse convertToResponse(FlashcardDeck deck) {
    return FlashcardDeckResponse.builder()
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
  }
}

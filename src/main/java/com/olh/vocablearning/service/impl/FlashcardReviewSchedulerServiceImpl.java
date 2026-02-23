package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;
import com.olh.vocablearning.repository.FlashcardDeckRepository;
import com.olh.vocablearning.repository.FlashcardErrorListRepository;
import com.olh.vocablearning.repository.FlashcardReviewConfigRepository;
import com.olh.vocablearning.service.FlashcardReviewDeckService;
import com.olh.vocablearning.service.FlashcardReviewSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashcardReviewSchedulerServiceImpl implements FlashcardReviewSchedulerService {

  private final FlashcardReviewDeckService flashcardReviewDeckService;
  private final FlashcardErrorListRepository flashcardErrorListRepository;
  private final FlashcardDeckRepository flashcardDeckRepository;
  private final FlashcardReviewConfigRepository flashcardReviewConfigRepository;

  @Override
  @Scheduled(cron = "0 0 9 * * ?") // Default: Every day at 9:00 AM - will be overridden by user configs
  @Transactional
  public void createDailyReviewDecksForAllUsers() {
    log.info("(createDailyReviewDecksForAllUsers) Starting daily review deck creation job");

    try {
      // Get all active review configs
      List<FlashcardReviewConfig> activeConfigs = flashcardReviewConfigRepository.findByIsActiveTrue();
      log.info("(createDailyReviewDecksForAllUsers) Found {} active review configs", activeConfigs.size());

      int successCount = 0;
      int skipCount = 0;

      for (FlashcardReviewConfig config : activeConfigs) {
        try {
          // Check if daily review is enabled for this user
          if (!config.getEnableDailyReview()) {
            log.debug("(createDailyReviewDecksForAllUsers) Daily review disabled for user {}", config.getUserId());
            continue;
          }

          FlashcardDeckResponse deck = createDailyReviewDeckForUser(config.getUserId());
          if (deck != null) {
            successCount++;
            log.debug("(createDailyReviewDecksForAllUsers) Created daily review deck for user {}: {}", config.getUserId(), deck.getName());
          } else {
            skipCount++;
            log.debug("(createDailyReviewDecksForAllUsers) No cards need review for user {}", config.getUserId());
          }
        } catch (Exception e) {
          log.error("(createDailyReviewDecksForAllUsers) Error creating daily review deck for user {}: {}", config.getUserId(), e.getMessage(), e);
        }
      }

      log.info("(createDailyReviewDecksForAllUsers) Daily review deck creation completed. Success: {}, Skipped: {}", successCount, skipCount);
    } catch (Exception e) {
      log.error("(createDailyReviewDecksForAllUsers) Error in daily review deck creation job: {}", e.getMessage(), e);
    }
  }

  @Override
  @Scheduled(cron = "0 0 9 * * MON") // Default: Every Monday at 9:00 AM - will be overridden by user configs
  @Transactional
  public void createWeeklyReviewDecksForAllUsers() {
    log.info("(createWeeklyReviewDecksForAllUsers) Starting weekly review deck creation job");

    try {
      // Get all active review configs
      List<FlashcardReviewConfig> activeConfigs = flashcardReviewConfigRepository.findByIsActiveTrue();
      log.info("(createWeeklyReviewDecksForAllUsers) Found {} active review configs", activeConfigs.size());

      int successCount = 0;
      int skipCount = 0;

      for (FlashcardReviewConfig config : activeConfigs) {
        try {
          // Check if weekly review is enabled for this user
          if (!config.getEnableWeeklyReview()) {
            log.debug("(createWeeklyReviewDecksForAllUsers) Weekly review disabled for user {}", config.getUserId());
            continue;
          }

          FlashcardDeckResponse deck = createWeeklyReviewDeckForUser(config.getUserId());
          if (deck != null) {
            successCount++;
            log.debug("(createWeeklyReviewDecksForAllUsers) Created weekly review deck for user {}: {}", config.getUserId(), deck.getName());
          } else {
            skipCount++;
            log.debug("(createWeeklyReviewDecksForAllUsers) No cards available for weekly review for user {}", config.getUserId());
          }
        } catch (Exception e) {
          log.error("(createWeeklyReviewDecksForAllUsers) Error creating weekly review deck for user {}: {}", config.getUserId(), e.getMessage(), e);
        }
      }

      log.info("(createWeeklyReviewDecksForAllUsers) Weekly review deck creation completed. Success: {}, Skipped: {}", successCount, skipCount);
    } catch (Exception e) {
      log.error("(createWeeklyReviewDecksForAllUsers) Error in weekly review deck creation job: {}", e.getMessage(), e);
    }
  }

  @Override
  public FlashcardDeckResponse createDailyReviewDeckForUser(Integer userId) {
    log.info("(createDailyReviewDeckForUser) Creating daily review deck for user {}", userId);

    try {
      // Get user's review configuration
      FlashcardReviewDeckService.ReviewDeckConfig config = flashcardReviewDeckService.getUserReviewConfig(userId);

      if (!config.getEnableDailyReview()) {
        log.debug("(createDailyReviewDeckForUser) Daily review disabled for user {}", userId);
        return null;
      }

      return flashcardReviewDeckService.createDailyReviewDeck(userId, config.getMaxCardsPerDay());
    } catch (Exception e) {
      log.error("(createDailyReviewDeckForUser) Error creating daily review deck for user {}: {}", userId, e.getMessage(), e);
      return null;
    }
  }

  @Override
  public FlashcardDeckResponse createWeeklyReviewDeckForUser(Integer userId) {
    log.info("(createWeeklyReviewDeckForUser) Creating weekly review deck for user {}", userId);

    try {
      // Get user's review configuration
      FlashcardReviewDeckService.ReviewDeckConfig config = flashcardReviewDeckService.getUserReviewConfig(userId);

      if (!config.getEnableWeeklyReview()) {
        log.debug("(createWeeklyReviewDeckForUser) Weekly review disabled for user {}", userId);
        return null;
      }

      // Use slightly higher card count for weekly review
      int weeklyMaxCards = Math.min(30, config.getMaxCardsPerDay() + 5);
      return flashcardReviewDeckService.createWeeklyReviewDeck(userId, weeklyMaxCards);
    } catch (Exception e) {
      log.error("(createWeeklyReviewDeckForUser) Error creating weekly review deck for user {}: {}", userId, e.getMessage(), e);
      return null;
    }
  }

  @Override
  public List<Integer> getUsersWithActiveErrors() {
    log.info("(getUsersWithActiveErrors) Getting users with active errors");

    // Get users who have active review configs and also have active errors
    List<FlashcardReviewConfig> activeConfigs = flashcardReviewConfigRepository.findByIsActiveTrue();

    return activeConfigs.stream()
          .map(FlashcardReviewConfig::getUserId)
          .filter(userId -> {
            // Check if user has active errors
            return flashcardErrorListRepository.findAll()
                  .stream()
                  .anyMatch(error -> error.getUserId().equals(userId) &&
                        error.getIsActive() &&
                        !error.getIsMastered());
          })
          .toList();
  }

  @Override
  @Scheduled(cron = "0 0 2 * * ?") // Every day at 2:00 AM
  @Transactional
  public void cleanupOldReviewDecks() {
    log.info("(cleanupOldReviewDecks) Starting cleanup of old review decks");

    try {
      // Delete review decks older than 7 days
      LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
      long cutoffTimestamp = cutoffDate.toInstant(ZoneOffset.UTC).toEpochMilli();

      List<FlashcardDeck> oldReviewDecks = flashcardDeckRepository.findAll()
            .stream()
            .filter(deck -> deck.getIsSystem() &&
                  (deck.getName().startsWith("Daily Review") || deck.getName().startsWith("Weekly Review")) &&
                  deck.getCreatedAt() < cutoffTimestamp)
            .toList();

      if (!oldReviewDecks.isEmpty()) {
        flashcardDeckRepository.deleteAll(oldReviewDecks);
        log.info("(cleanupOldReviewDecks) Deleted {} old review decks", oldReviewDecks.size());
      } else {
        log.info("(cleanupOldReviewDecks) No old review decks to clean up");
      }
    } catch (Exception e) {
      log.error("(cleanupOldReviewDecks) Error during cleanup: {}", e.getMessage(), e);
    }
  }
}


package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;
import com.olh.vocablearning.repository.FlashcardReviewConfigRepository;
import com.olh.vocablearning.service.DynamicSchedulerService;
import com.olh.vocablearning.service.FlashcardReviewSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicSchedulerServiceImpl implements DynamicSchedulerService {

  private final FlashcardReviewConfigRepository flashcardReviewConfigRepository;
  private final FlashcardReviewSchedulerService flashcardReviewSchedulerService;

  @Override
  public void scheduleDailyReviewForUser(Integer userId, FlashcardReviewConfig config) {
    log.info("(scheduleDailyReviewForUser) Scheduling daily review for user {} with cron: {}", userId, config.getDailyReviewCron());
    
    // Note: In a real implementation, you would use a dynamic scheduler like Quartz
    // For now, we'll use the existing @Scheduled annotation approach
    // The actual scheduling logic would be implemented in the scheduler service
  }

  @Override
  public void scheduleWeeklyReviewForUser(Integer userId, FlashcardReviewConfig config) {
    log.info("(scheduleWeeklyReviewForUser) Scheduling weekly review for user {} with cron: {}", userId, config.getWeeklyReviewCron());
    
    // Note: In a real implementation, you would use a dynamic scheduler like Quartz
    // For now, we'll use the existing @Scheduled annotation approach
    // The actual scheduling logic would be implemented in the scheduler service
  }

  @Override
  public void removeScheduledTasksForUser(Integer userId) {
    log.info("(removeScheduledTasksForUser) Removing scheduled tasks for user {}", userId);
    
    // Note: In a real implementation, you would remove the scheduled tasks from Quartz
    // For now, this is a placeholder
  }

  @Override
  public List<FlashcardReviewConfig> getActiveReviewConfigs() {
    return flashcardReviewConfigRepository.findByIsActiveTrue();
  }

  @Override
  @Scheduled(cron = "0 0 0 * * ?") // Run once per day at midnight to initialize scheduling
  public void initializeSchedulingForAllUsers() {
    log.info("(initializeSchedulingForAllUsers) Initializing scheduling for all active users");
    
    List<FlashcardReviewConfig> activeConfigs = getActiveReviewConfigs();
    log.info("(initializeSchedulingForAllUsers) Found {} active review configs", activeConfigs.size());
    
    for (FlashcardReviewConfig config : activeConfigs) {
      try {
        if (config.getEnableDailyReview()) {
          scheduleDailyReviewForUser(config.getUserId(), config);
        }
        if (config.getEnableWeeklyReview()) {
          scheduleWeeklyReviewForUser(config.getUserId(), config);
        }
      } catch (Exception e) {
        log.error("(initializeSchedulingForAllUsers) Error scheduling for user {}: {}", config.getUserId(), e.getMessage(), e);
      }
    }
  }
}

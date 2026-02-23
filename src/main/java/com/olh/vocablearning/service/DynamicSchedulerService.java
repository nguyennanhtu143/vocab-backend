package com.olh.vocablearning.service;

import com.olh.vocablearning.entity.flashcard.FlashcardReviewConfig;

import java.util.List;

public interface DynamicSchedulerService {
  
  /**
   * Schedule daily review for a specific user based on their config
   * @param userId the user ID
   * @param config the user's review config
   */
  void scheduleDailyReviewForUser(Integer userId, FlashcardReviewConfig config);
  
  /**
   * Schedule weekly review for a specific user based on their config
   * @param userId the user ID
   * @param config the user's review config
   */
  void scheduleWeeklyReviewForUser(Integer userId, FlashcardReviewConfig config);
  
  /**
   * Remove scheduled tasks for a user
   * @param userId the user ID
   */
  void removeScheduledTasksForUser(Integer userId);
  
  /**
   * Get all active review configs that need scheduling
   * @return list of active configs
   */
  List<FlashcardReviewConfig> getActiveReviewConfigs();
  
  /**
   * Initialize scheduling for all active users
   */
  void initializeSchedulingForAllUsers();
}

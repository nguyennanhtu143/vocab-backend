package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;

import java.util.List;

public interface FlashcardReviewSchedulerService {
  
  /**
   * Scheduled job to create daily review decks for all users
   * Runs every day at configured time (default: 9:00 AM)
   */
  void createDailyReviewDecksForAllUsers();
  
  /**
   * Scheduled job to create weekly review decks for all users
   * Runs every Monday at configured time
   */
  void createWeeklyReviewDecksForAllUsers();
  
  /**
   * Create daily review deck for a specific user
   * @param userId the user ID
   * @return the created deck or null if no cards need review
   */
  FlashcardDeckResponse createDailyReviewDeckForUser(Integer userId);
  
  /**
   * Create weekly review deck for a specific user
   * @param userId the user ID
   * @return the created deck or null if no cards available
   */
  FlashcardDeckResponse createWeeklyReviewDeckForUser(Integer userId);
  
  /**
   * Get all users who have active error cards that need review
   * @return list of user IDs
   */
  List<Integer> getUsersWithActiveErrors();
  
  /**
   * Clean up old review decks (older than configured days)
   */
  void cleanupOldReviewDecks();
}


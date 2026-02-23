package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.response.flashcard.FlashcardDeckResponse;
import com.olh.vocablearning.dto.response.flashcard.FlashcardErrorListResponse;
import com.olh.vocablearning.entity.flashcard.FlashcardDeck;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

public interface FlashcardReviewDeckService {
  
  /**
   * Create a daily review deck for a user based on their error list
   * @param userId the user ID
   * @param maxCards maximum number of cards in the review deck (10-20)
   * @return the created review deck
   */
  FlashcardDeckResponse createDailyReviewDeck(Integer userId, Integer maxCards);
  
  /**
   * Create a weekly review deck for a user
   * @param userId the user ID
   * @param maxCards maximum number of cards in the review deck
   * @return the created review deck
   */
  FlashcardDeckResponse createWeeklyReviewDeck(Integer userId, Integer maxCards);
  
  /**
   * Get cards that need review based on spaced repetition algorithm
   * @param userId the user ID
   * @param maxCards maximum number of cards to return
   * @return list of cards that need review
   */
  List<FlashcardErrorListResponse> getCardsNeedingReview(Integer userId, Integer maxCards);
  
  /**
   * Create or update a review deck with given cards
   * @param userId the user ID
   * @param deckName the name of the review deck
   * @param errorCards the cards to include in the deck
   * @return the created/updated deck
   */
  FlashcardDeckResponse createReviewDeckFromErrors(Integer userId, String deckName, List<FlashcardErrorListResponse> errorCards);
  
  /**
   * Check if a review deck already exists for today
   * @param userId the user ID
   * @return the existing deck if found, null otherwise
   */
  FlashcardDeck findTodayReviewDeck(Integer userId);
  
  /**
   * Get user's review deck configuration (max cards per day, etc.)
   * @param userId the user ID
   * @return configuration object
   */
  ReviewDeckConfig getUserReviewConfig(Integer userId);
  
  /**
   * Update user's review deck configuration
   * @param userId the user ID
   * @param config the new configuration
   */
  void updateUserReviewConfig(Integer userId, ReviewDeckConfig config);
  
  /**
   * Configuration class for review deck settings
   */
  @Setter
  @Getter
  @NoArgsConstructor
  class ReviewDeckConfig {
    private Integer maxCardsPerDay = 15;
    private Integer minCardsPerDay = 10;
    private Boolean enableDailyReview = true;
    private Boolean enableWeeklyReview = true;
    private String reviewTime = "09:00"; // Default review time
    private String dailyReviewCron = "0 0 9 * * ?"; // Default: Every day at 9:00 AM
    private String weeklyReviewCron = "0 0 9 * * MON"; // Default: Every Monday at 9:00 AM
    
    public ReviewDeckConfig(Integer maxCardsPerDay, Integer minCardsPerDay, Boolean enableDailyReview, Boolean enableWeeklyReview, String reviewTime) {
      this.maxCardsPerDay = maxCardsPerDay;
      this.minCardsPerDay = minCardsPerDay;
      this.enableDailyReview = enableDailyReview;
      this.enableWeeklyReview = enableWeeklyReview;
      this.reviewTime = reviewTime;
    }

    public ReviewDeckConfig(Integer maxCardsPerDay, Integer minCardsPerDay, Boolean enableDailyReview, Boolean enableWeeklyReview, String reviewTime, String dailyReviewCron, String weeklyReviewCron) {
      this.maxCardsPerDay = maxCardsPerDay;
      this.minCardsPerDay = minCardsPerDay;
      this.enableDailyReview = enableDailyReview;
      this.enableWeeklyReview = enableWeeklyReview;
      this.reviewTime = reviewTime;
      this.dailyReviewCron = dailyReviewCron;
      this.weeklyReviewCron = weeklyReviewCron;
    }
  }
}


package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "flashcard_review_config")
public class FlashcardReviewConfig extends BaseEntityWithUpdater<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "max_cards_per_day")
  private Integer maxCardsPerDay = 15;

  @Column(name = "min_cards_per_day")
  private Integer minCardsPerDay = 10;

  @Column(name = "enable_daily_review")
  private Boolean enableDailyReview = true;

  @Column(name = "enable_weekly_review")
  private Boolean enableWeeklyReview = true;

  @Column(name = "review_time")
  private String reviewTime = "09:00"; // Format: HH:mm

  @Column(name = "daily_review_cron")
  private String dailyReviewCron = "0 0 9 * * ?"; // Default: Every day at 9:00 AM

  @Column(name = "weekly_review_cron")
  private String weeklyReviewCron = "0 0 9 * * MON"; // Default: Every Monday at 9:00 AM

  @Column(name = "is_active")
  private Boolean isActive = true;
}

package com.olh.vocablearning.dto.response.flashcard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlashcardReviewConfigResponse {
    private Integer id;
    private Integer userId;
    private Integer maxCardsPerDay;
    private Integer minCardsPerDay;
    private Boolean enableDailyReview;
    private Boolean enableWeeklyReview;
    private String reviewTime;
    private String dailyReviewCron;
    private String weeklyReviewCron;
    private Boolean isActive;
    private Long createdAt;
    private Long lastUpdatedAt;
}

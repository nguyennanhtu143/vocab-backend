package com.olh.vocablearning.dto.request.flashcard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.utils.anotation.ValidCron;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateFlashcardReviewConfigRequest {
  private Integer userId;

  @Min(value = 5, message = "Max cards per day must be at least 5")
  @Max(value = 50, message = "Max cards per day must not exceed 50")
  private Integer maxCardsPerDay;

  @Min(value = 1, message = "Min cards per day must be at least 1")
  @Max(value = 30, message = "Min cards per day must not exceed 30")
  private Integer minCardsPerDay;

  private Boolean enableDailyReview;

  private Boolean enableWeeklyReview;

  @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$", message = "Review time must be in HH:mm format")
  private String reviewTime;

  @ValidCron
  private String dailyReviewCron;

  @ValidCron
  private String weeklyReviewCron;

  private Boolean isActive;
}

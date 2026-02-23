package com.olh.vocablearning.constants;

import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardSettingsRequest;
import com.olh.vocablearning.dto.request.flashcard.CreateFlashcardReviewConfigRequest;
import com.olh.vocablearning.entity.flashcard.FlashcardSettings;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class CommonConstants {
  public static final String SUCCESS = "success";
  public static final int DEFAULT_PAGE = 1;
  public static final int DEFAULT_PAGE_SIZE = 10;
  public static final String DEFAULT_PAGE_IN_STRING = "1";
  public static final String DEFAULT_PAGE_SIZE_IN_STRING = "10";
  public static final int MAX_PAGE_SIZE = 100;
  public static final long DEFAULT_USER_ID = -1L;
  public static final int DEFAULT_USER_ID_IN_INT = -1;

  public static class FlashcardConstant {
    private FlashcardConstant() {
    }

    public static final CreateFlashcardSettingsRequest defaultSetting = CreateFlashcardSettingsRequest
          .builder()
          .cardsPerSession(10)
          .autoAudio(false)
          .cardFaceOrder(FlashcardSettings.CardFaceOrder.ENGLISH_FIRST)
          .showExamples(true)
          .build();
  }

  public static class FlashcardReviewConstant {
    private FlashcardReviewConstant() {
    }

    public static final CreateFlashcardReviewConfigRequest defaultReviewConfig = CreateFlashcardReviewConfigRequest
          .builder()
          .maxCardsPerDay(15)
          .minCardsPerDay(10)
          .enableDailyReview(true)
          .enableWeeklyReview(true)
          .reviewTime("09:00")
          .dailyReviewCron("0 0 9 * * ?")
          .weeklyReviewCron("0 0 9 * * MON")
          .isActive(true)
          .build();
  }
}

package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntity;
import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "flashcard_error_list")
public class FlashcardErrorList extends BaseEntityWithUpdater<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "session_id")
  private Integer sessionId;

  @Column(name = "flashcard_id")
  private Integer flashcardId;

  @Column(name = "deck_id")
  private Integer deckId;

  @Column(name = "error_count")
  @Builder.Default
  private Integer errorCount = 1;

  @Column(name = "last_error_time")
  private Long lastErrorTime;

  @Column(name = "answer_time")
  private Integer answerTime;

  @Column(name = "is_mastered")
  @Builder.Default
  private Boolean isMastered = false;

  @Column(name = "next_review_time")
  private Long nextReviewTime;

  @Column(name = "review_interval_days")
  @Builder.Default
  private Integer reviewIntervalDays = 1;

  @Column(name = "difficulty_factor")
  @Builder.Default
  private Double difficultyFactor = 2.5;

  @Column(name = "is_active")
  @Builder.Default
  private Boolean isActive = true;
}

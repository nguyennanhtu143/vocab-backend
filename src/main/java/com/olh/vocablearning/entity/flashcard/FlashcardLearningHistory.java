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
@Table(name = "flashcard_learning_history")
public class FlashcardLearningHistory extends BaseEntityWithUpdater<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "flashcard_id")
  private Integer flashcardId;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private LearningStatus status;

  @Column(name = "next_review_date")
  private Long nextReviewDate;

  @Column(name = "ease_factor")
  private Float easeFactor = 2.5f;

  @Column(name = "interval")
  private Integer interval = 1;

  @Column(name = "repetitions")
  private Integer repetitions = 0;

  public enum LearningStatus {
    KNOWN, UNKNOWN, REVIEWING
  }
} 
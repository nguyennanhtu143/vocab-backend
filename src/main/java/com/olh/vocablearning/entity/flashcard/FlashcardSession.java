package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "flashcard_sessions")
public class FlashcardSession extends BaseEntity<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "deck_id")
  private Integer deckId;

  @Column(name = "cards_studied")
  private Integer cardsStudied = 0;

  @Column(name = "cards_correct")
  private Integer cardsCorrect = 0;

  @Column(name = "estimated_time_minutes")
  private Integer estimatedTimeMinutes;

  @Column(name = "is_paused")
  private Boolean isPaused = false;

  @Column(name = "paused_at")
  private Long pausedAt;

  @Column(name = "start_time")
  private Long startTime;

  @Column(name = "end_time")
  private Long endTime;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private SessionStatus status = SessionStatus.IN_PROGRESS;

  public enum SessionStatus {
    IN_PROGRESS, COMPLETED, ABANDONED, PAUSED
  }
} 
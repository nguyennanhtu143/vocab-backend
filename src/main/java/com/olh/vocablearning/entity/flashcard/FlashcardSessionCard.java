package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "flashcard_session_cards")
public class FlashcardSessionCard extends BaseEntity<Integer> {
  @Column(name = "session_id")
  private Integer sessionId;

  @Column(name = "flashcard_id")
  private Integer flashcardId;

  @Column(name = "is_correct")
  private Boolean isCorrect;

  @Column(name = "answer_time")
  private Integer answerTime;
} 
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
@Table(name = "flashcard_settings")
public class FlashcardSettings extends BaseEntityWithUpdater<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "cards_per_session")
  private Integer cardsPerSession = 20;

  @Column(name = "card_face_order")
  @Enumerated(EnumType.STRING)
  private CardFaceOrder cardFaceOrder = CardFaceOrder.ENGLISH_FIRST;

  @Column(name = "auto_audio")
  private Boolean autoAudio = true;

  @Column(name = "show_examples")
  private Boolean showExamples = true;

  public enum CardFaceOrder {
    ENGLISH_FIRST, VIETNAMESE_FIRST, RANDOM
  }
} 
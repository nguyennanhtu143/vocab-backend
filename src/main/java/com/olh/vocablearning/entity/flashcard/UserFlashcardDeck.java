package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_flashcard_decks")
public class UserFlashcardDeck extends BaseEntity<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "deck_id")
  private Integer deckId;

  @Column(name = "is_favorited")
  private Boolean isFavorited = false;

  @Column(name = "last_studied_at")
  private Long lastStudiedAt;

  @Column(name = "progress_percent")
  private Double progressPercent = 0.0;
} 
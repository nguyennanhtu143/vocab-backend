package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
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
@Table(name = "flashcards")
public class Flashcard extends BaseEntityWithUpdater<Integer> {
  @Column(name = "deck_id")
  private Integer deckId;

  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "custom_front")
  private String customFront;

  @Column(name = "custom_back")
  private String customBack;

  @Column(name = "custom_example")
  private String customExample;

  @Column(name = "custom_audio_url")
  private String customAudioUrl;

  @Column(name = "note")
  private String note;

  @Column(name = "order_index")
  private Integer orderIndex = 0;

  @Column(name = "is_active")
  private Boolean isActive = true;
} 
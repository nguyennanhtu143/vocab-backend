package com.olh.vocablearning.entity.flashcard;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "flashcard_decks")
@Builder
public class FlashcardDeck extends BaseEntityWithUpdater<Integer> {
  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "is_system")
  private Boolean isSystem = false;

  @Column(name = "topic_id")
  private Integer topicId;

  @Column(name = "level_id")
  private Integer levelId;

  @Column(name = "image_url")
  private String imageUrl;

  @Column(name = "card_count")
  private Integer cardCount = 0;

  @Column(name = "is_public")
  private Boolean isPublic = false;

  @Column(name = "progress_bar_color")
  private String progressBarColor = "indigo";

  @Column(name = "is_active_selection")
  private Boolean isActiveSelection = false;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private FlashcardDeckStatus status = FlashcardDeckStatus.ACTIVE;

  public enum FlashcardDeckStatus {
    ACTIVE, DRAFT, ARCHIVED
  }
} 
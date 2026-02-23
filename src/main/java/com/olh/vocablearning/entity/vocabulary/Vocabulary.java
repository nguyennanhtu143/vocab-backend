package com.olh.vocablearning.entity.vocabulary;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import static com.olh.vocablearning.utils.NGramUtils.generateNgram;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vocabularies")
public class Vocabulary extends BaseEntityWithUpdater<Integer> {
  private String word;

  private String pronunciation;

  private String imageUrl;

  private String audioUrl;

  private String notes;

  private String publicNotes;

  private Integer topicId;

  private Integer levelId;

  private String toeicScoreRange;

  private String wordNgram;

  @Enumerated(EnumType.STRING)
  private VocabularyStatus status = VocabularyStatus.ACTIVE;

  public enum VocabularyStatus {
    ACTIVE, DRAFT, REVIEW, DELETED
  }

  @PrePersist
  @PreUpdate
  public void updateNgram() {
    this.wordNgram = generateNgram(this.word);
  }
}
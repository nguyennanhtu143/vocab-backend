package com.olh.vocablearning.entity.vocabulary;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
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
@Table(name = "vocabulary_user_notes")
public class VocabularyUserNote extends BaseEntityWithUpdater<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "note", nullable = false)
  private String note;
}
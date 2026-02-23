package com.olh.vocablearning.entity.vocabulary;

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
@Table(name = "related_words")
public class RelatedWord extends BaseEntity<Integer> {
  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "related_word", nullable = false)
  private String relatedWord;
}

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
@Table(name = "vocabulary_meanings")
public class VocabularyMeaning extends BaseEntity<Integer> {
  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "word_type_id")
  private Integer wordTypeId;

  @Column(name = "meaning_english")
  private String meaningEnglish;

  @Column(name = "meaning_vietnamese", nullable = false)
  private String meaningVietnamese;
}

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
@Table(name = "examples")
public class Example extends BaseEntity<Integer> {
  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "example_english", nullable = false)
  private String exampleEnglish;

  @Column(name = "example_vietnamese", nullable = false)
  private String exampleVietnamese;

  @Column(name = "audio_url")
  private String audioUrl;
}

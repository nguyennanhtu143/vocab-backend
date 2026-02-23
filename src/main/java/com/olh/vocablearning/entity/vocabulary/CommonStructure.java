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
@Table(name = "common_structures")
public class CommonStructure extends BaseEntity<Integer> {
  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(name = "structure_english", nullable = false)
  private String structureEnglish;

  @Column(name = "structure_vietnamese")
  private String structureVietnamese;
}

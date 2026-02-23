package com.olh.vocablearning.entity.vocabulary;


import com.olh.vocablearning.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "synonyms")
public class Synonym extends BaseEntity<Long> {
  @Column(name = "vocabulary_id")
  private Integer vocabularyId;

  @Column(nullable = false)
  private String synonym;
}

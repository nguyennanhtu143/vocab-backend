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
@Table(name = "favorite_vocabularies")
public class FavoriteVocabulary extends BaseEntity<Integer> {
  @Column(name = "user_id")
  private Integer userId;

  @Column(name = "vocabulary_id")
  private Integer vocabularyId;
}

package com.olh.vocablearning.entity.level;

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
@Table(name = "levels")
public class Level extends BaseEntityWithUpdater<Integer> {
  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "min_score")
  private Integer minScore;

  @Column(name = "max_score")
  private Integer maxScore;
}
package com.olh.vocablearning.entity.topic;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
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
@Table(name = "topics")
public class Topic extends BaseEntityWithUpdater<Integer> {
  private String name;
  private String description;
  private String imageUrl;
  private Integer orderIndex = 0;
  private Boolean isActive = true;
}

package com.olh.vocablearning.entity.base;

import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import java.io.Serializable;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
public abstract class BaseEntityWithUpdater<ID extends Serializable> extends BaseEntity<ID> {
  @LastModifiedBy
  private Long lastUpdatedBy;

  @LastModifiedDate
  private Long lastUpdatedAt;
}



package com.olh.vocablearning.service.base;

import com.olh.vocablearning.entity.base.BaseEntity;

import java.io.Serializable;
import java.util.List;

public interface BaseService<T extends BaseEntity<ID>, ID extends Serializable> {
  T create(T entity);

  T update(ID id, T entity);

  void delete(ID id);

  T get(ID id);

  List<T> list();
}


package com.olh.vocablearning.service.base.impl;


import com.olh.vocablearning.entity.base.BaseEntity;
import com.olh.vocablearning.exception.base.NotFoundException;
import com.olh.vocablearning.repository.base.BaseRepository;
import com.olh.vocablearning.service.base.BaseService;

import java.io.Serializable;
import java.util.List;


public class BaseServiceImpl<T extends BaseEntity<ID>, ID extends Serializable> implements BaseService<T, ID> {

  private final BaseRepository<T, ID> repository;

  public BaseServiceImpl(BaseRepository<T, ID> repository) {
    this.repository = repository;
  }

  @Override
  public T create(T entity) {
    return repository.save(entity);
  }

  @Override
  public T update(ID id, T entity) {
    if (!repository.existsById(id)) {
      throw new NotFoundException();
    }
    return repository.save(entity);
  }

  @Override
  public void delete(ID id) {
    if (!repository.existsById(id)) {
      throw new NotFoundException();
    }
    repository.deleteById(id);
  }

  @Override
  public T get(ID id) {
    return repository.findById(id)
          .orElseThrow(NotFoundException::new);
  }

  @Override
  public List<T> list() {
    return repository.findAll();
  }
}

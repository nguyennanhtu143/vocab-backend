package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.UserFilterRequest;
import com.olh.vocablearning.dto.request.UserUpdateRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.entity.User;
import org.springframework.data.domain.Pageable;

public interface UserService {
  UserResponse create(UserCreateRequest request);

  UserResponse update(Long id, UserUpdateRequest request);

  UserResponse get(Long id);

  void delete(Long id);

  PageResponse<UserResponse> getAll(Pageable pageable);

  PageResponse<UserResponse> filter(UserFilterRequest request);

  User getEntity(Long id);

  User findByUsername(String username);

  void save(User user);
} 
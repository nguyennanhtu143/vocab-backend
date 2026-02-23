package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.UserFilterRequest;
import com.olh.vocablearning.dto.request.UserUpdateRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.entity.User;
import com.olh.vocablearning.exception.user.UserConflictException;
import com.olh.vocablearning.exception.user.UserNotFoundException;
import com.olh.vocablearning.repository.UserRepository;
import com.olh.vocablearning.service.UserService;
import com.olh.vocablearning.utils.DateUtils;
import com.olh.vocablearning.utils.PasswordEncoderUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
  private final UserRepository userRepository;


  @Override
  @Transactional
  public UserResponse create(UserCreateRequest request) {
    if (userRepository.existsByUsername(request.getUsername())) {
      throw new UserConflictException("username", request.getUsername());
    }
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new UserConflictException("email", request.getEmail());
    }

    User user = new User();
    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());
    user.setPasswordHash(PasswordEncoderUtils.getPasswordEncoder().encode(request.getPassword()));
    user.setFullName(request.getFullName());
    user.setAvatarUrl(request.getAvatarUrl());

    user = userRepository.save(user);
    return UserResponse.from(user);
  }

  @Override
  @Transactional
  public UserResponse update(Long id, UserUpdateRequest request) {
    User user = getEntity(id);

    if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
      if (userRepository.existsByUsername(request.getUsername())) {
        throw new UserConflictException("username", request.getUsername());
      }
      user.setUsername(request.getUsername());
    }
    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new UserConflictException("email", request.getEmail());
      }
      user.setEmail(request.getEmail());
    }

    user.setFullName(request.getFullName());
    user.setAvatarUrl(request.getAvatarUrl());
    user.setIsActive(request.getIsActive());
    user = userRepository.save(user);
    return UserResponse.from(user);
  }

  @Override
  public UserResponse get(Long id) {
    return UserResponse.from(getEntity(id));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    User user = getEntity(id);
    userRepository.delete(user);
  }

  @Override
  public PageResponse<UserResponse> getAll(Pageable pageable) {
    Page<User> userPage = userRepository.findAll(pageable);
    List<UserResponse> userResponses = userPage.getContent().stream()
          .map(UserResponse::from)
          .collect(Collectors.toList());
    return PageResponse.of(userResponses, (int) userPage.getTotalElements());
  }

  @Override
  public User getEntity(Long id) {
    return userRepository.findById(id)
          .orElseThrow(() -> new UserNotFoundException(id));
  }

  @Override
  public User findByUsername(String username) {
    return userRepository.findByUsername(username).orElseThrow(UserNotFoundException::new);
  }

  @Override
  public void save(User user) {
    userRepository.save(user);
  }

  @Override
  public PageResponse<UserResponse> filter(UserFilterRequest request) {
    Pageable pageable = PageRequest.of(
          request.getPage() != null ? request.getPage() : 0,
          request.getSize() != null ? request.getSize() : 10
    );

    Long fromDate = DateUtils.getStartOfDayInLong(request.getTime() == null ? null : request.getTime().getFrom());
    Long toDate = DateUtils.getEndOfDayInLong(request.getTime() == null ? null : request.getTime().getTo());

    Page<User> userPage = userRepository.filterUsers(
          request.getKeyword(),
          fromDate,
          toDate,
          pageable
    );

    List<UserResponse> userResponses = userPage.getContent().stream()
          .map(UserResponse::from)
          .collect(Collectors.toList());

    return PageResponse.of(userResponses, (int) userPage.getTotalElements());
  }
} 
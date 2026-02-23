package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.UserUpdateRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.facade.UserFacadeService;
import com.olh.vocablearning.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFacadeServiceImpl implements UserFacadeService {
    private final UserService userService;

    @Override
    public UserResponse create(UserCreateRequest request) {
        return userService.create(request);
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        return userService.update(id, request);
    }

    @Override
    public UserResponse get(Long id) {
        return userService.get(id);
    }

    @Override
    public void delete(Long id) {
        userService.delete(id);
    }

    @Override
    public PageResponse<UserResponse> getAll(Pageable pageable) {
        return userService.getAll(pageable);
    }
} 
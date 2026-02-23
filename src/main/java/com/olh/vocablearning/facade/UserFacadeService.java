package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.UserUpdateRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserFacadeService {
    UserResponse create(UserCreateRequest request);
    UserResponse update(Long id, UserUpdateRequest request);
    UserResponse get(Long id);
    void delete(Long id);
    PageResponse<UserResponse> getAll(Pageable pageable);
} 
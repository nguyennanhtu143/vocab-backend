package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.UserCreateRequest;
import com.olh.vocablearning.dto.request.UserFilterRequest;
import com.olh.vocablearning.dto.request.UserUpdateRequest;
import com.olh.vocablearning.dto.response.UserResponse;
import com.olh.vocablearning.facade.UserFacadeService;
import com.olh.vocablearning.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.UserConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserFacadeService userFacadeService;
    private final UserService userService;

    @PostMapping
    public GeneralResponse<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        log.info("(create) request: {}", request);
        return GeneralResponse.ofSuccess(SUCCESS, userFacadeService.create(request));
    }

    @PutMapping("/{id}")
    public GeneralResponse<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        log.info("(update) id: {}, request: {}", id, request);
        return GeneralResponse.ofSuccess(SUCCESS, userFacadeService.update(id, request));
    }

    @GetMapping("/{id}")
    public GeneralResponse<UserResponse> get(@PathVariable Long id) {
        log.info("(get) id: {}", id);
        return GeneralResponse.ofSuccess(SUCCESS, userFacadeService.get(id));
    }

    @DeleteMapping("/{id}")
    public GeneralResponse<Void> delete(@PathVariable Long id) {
        log.info("(delete) id: {}", id);
        userFacadeService.delete(id);
        return GeneralResponse.ofSuccess(SUCCESS, null);
    }

    @GetMapping
    public GeneralResponse<PageResponse<UserResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("(getAll) page: {}, size: {}", page, size);
        return GeneralResponse.ofSuccess(SUCCESS, userFacadeService.getAll(PageRequest.of(page, size)));
    }

    @PostMapping("/filter")
    public ResponseEntity<PageResponse<UserResponse>> filter(@RequestBody UserFilterRequest request) {
        return ResponseEntity.ok(userService.filter(request));
    }
} 
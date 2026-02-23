package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.SystemLogFilterRequest;
import com.olh.vocablearning.dto.response.SystemLogResponse;
import com.olh.vocablearning.entity.SystemLog;
import com.olh.vocablearning.repository.SystemLogRepository;
import com.olh.vocablearning.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl implements SystemLogService {
    private final SystemLogRepository systemLogRepository;

    @Override
    public PageResponse<SystemLogResponse> getByUserId(SystemLogFilterRequest request) {
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 10
        );

        Page<SystemLog> systemLogPage = systemLogRepository.findByCreatedBy(request.getUserId(), pageable);
        List<SystemLogResponse> systemLogResponses = systemLogPage.getContent().stream()
                .map(SystemLogResponse::from)
                .collect(Collectors.toList());

        return PageResponse.of(systemLogResponses, (int) systemLogPage.getTotalElements());
    }

    @Override
    public void save(SystemLog systemLog) {
        systemLogRepository.save(systemLog);
    }
} 
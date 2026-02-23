package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.SystemLogFilterRequest;
import com.olh.vocablearning.dto.response.SystemLogResponse;
import com.olh.vocablearning.facade.SystemLogFacadeService;
import com.olh.vocablearning.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemLogFacadeServiceImpl implements SystemLogFacadeService {
    private final SystemLogService systemLogService;

    @Override
    public PageResponse<SystemLogResponse> getByUserId(SystemLogFilterRequest request) {
        return systemLogService.getByUserId(request);
    }
} 
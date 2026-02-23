package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.SystemLogFilterRequest;
import com.olh.vocablearning.dto.response.SystemLogResponse;
import com.olh.vocablearning.entity.SystemLog;

public interface SystemLogService {
    PageResponse<SystemLogResponse> getByUserId(SystemLogFilterRequest request);
    void save(SystemLog systemLog);
} 
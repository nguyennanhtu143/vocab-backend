package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.SystemLogFilterRequest;
import com.olh.vocablearning.dto.response.SystemLogResponse;

public interface SystemLogFacadeService {
    PageResponse<SystemLogResponse> getByUserId(SystemLogFilterRequest request);
} 
package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.SystemLogFilterRequest;
import com.olh.vocablearning.dto.response.SystemLogResponse;
import com.olh.vocablearning.facade.SystemLogFacadeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.UserConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/system-logs")
@RequiredArgsConstructor
public class SystemLogController {
    private final SystemLogFacadeService systemLogFacadeService;

    @PostMapping("/user")
    public GeneralResponse<PageResponse<SystemLogResponse>> getByUserId(@RequestBody SystemLogFilterRequest request) {
        log.info("(getByUserId) request: {}", request);
        return GeneralResponse.ofSuccess(SUCCESS, systemLogFacadeService.getByUserId(request));
    }
} 
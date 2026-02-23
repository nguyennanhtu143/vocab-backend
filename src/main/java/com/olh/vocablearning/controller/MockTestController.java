package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.mocktest.CreateMockTestRequest;
import com.olh.vocablearning.dto.request.mocktest.SubmitMockTestRequest;
import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestOverviewResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResultResponse;
import com.olh.vocablearning.facade.MockTestFacadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.CommonConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/mock-tests")
@RequiredArgsConstructor
public class MockTestController {

  private final MockTestFacadeService mockTestFacadeService;

  @PostMapping("")
  public GeneralResponse<MockTestResponse> createMockTest(
        @Valid @RequestBody CreateMockTestRequest request) {
    log.info("(createMockTest) request: {}", request);

    MockTestResponse response = mockTestFacadeService.createMockTest(request);

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }

  @PostMapping("/submit")
  public GeneralResponse<MockTestResultResponse> submitMockTest(
        @Valid @RequestBody SubmitMockTestRequest request) {
    log.info("(submitMockTest) testSessionId: {}", request.getTestSessionId());

    MockTestResultResponse response = mockTestFacadeService.submitMockTest(request);

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }

  @GetMapping("/history")
  public GeneralResponse<PageResponse<MockTestHistoryResponse>> getMockTestHistory(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    log.info("(getMockTestHistory) page: {}, size: {}", page, size);

    Pageable pageable = PageRequest.of(page, size);
    PageResponse<MockTestHistoryResponse> response = mockTestFacadeService.getMockTestHistory(pageable);

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }

  @GetMapping("/{testSessionId}/result")
  public GeneralResponse<MockTestResultResponse> getMockTestResult(
        @PathVariable Integer testSessionId) {
    log.info("(getMockTestResult) testSessionId: {}", testSessionId);

    MockTestResultResponse response = mockTestFacadeService.getMockTestResult(testSessionId);

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }

  @PutMapping("/{testSessionId}/cancel")
  public GeneralResponse<Void> cancelMockTest(
        @PathVariable Integer testSessionId) {
    log.info("(cancelMockTest) testSessionId: {}", testSessionId);

    mockTestFacadeService.cancelMockTest(testSessionId);

    return GeneralResponse.ofSuccess(SUCCESS);
  }

  @GetMapping("/overview")
  public GeneralResponse<MockTestOverviewResponse> getMockTestOverview() {
    log.info("(getMockTestOverview)");

    MockTestOverviewResponse response = mockTestFacadeService.getMockTestOverview();

    return GeneralResponse.ofSuccess(SUCCESS, response);
  }
} 
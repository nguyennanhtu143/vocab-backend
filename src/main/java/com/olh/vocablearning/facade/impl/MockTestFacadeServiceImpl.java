package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.mocktest.CreateMockTestRequest;
import com.olh.vocablearning.dto.request.mocktest.SubmitMockTestRequest;
import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestOverviewResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResultResponse;
import com.olh.vocablearning.facade.MockTestFacadeService;
import com.olh.vocablearning.service.MockTestService;
import com.olh.vocablearning.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MockTestFacadeServiceImpl implements MockTestFacadeService {

  private final MockTestService mockTestService;

  @Override
  public MockTestResponse createMockTest(CreateMockTestRequest request) {
    log.info("(createMockTest) request: {}", request);

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(createMockTest) userId: {}", userId);

    return mockTestService.createMockTest(userId, request);
  }

  @Override
  public MockTestResultResponse submitMockTest(SubmitMockTestRequest request) {
    log.info("(submitMockTest) testSessionId: {}", request.getTestSessionId());

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(submitMockTest) userId: {}", userId);

    return mockTestService.submitMockTest(userId, request);
  }

  @Override
  public PageResponse<MockTestHistoryResponse> getMockTestHistory(Pageable pageable) {
    log.info("(getMockTestHistory) pageable: {}", pageable);

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(getMockTestHistory) userId: {}", userId);

    return mockTestService.getMockTestHistory(userId, pageable);
  }

  @Override
  public MockTestResultResponse getMockTestResult(Integer testSessionId) {
    log.info("(getMockTestResult) testSessionId: {}", testSessionId);

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(getMockTestResult) userId: {}", userId);

    return mockTestService.getMockTestResult(userId, testSessionId);
  }

  @Override
  public void cancelMockTest(Integer testSessionId) {
    log.info("(cancelMockTest) testSessionId: {}", testSessionId);

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(cancelMockTest) userId: {}", userId);

    mockTestService.cancelMockTest(userId, testSessionId);
  }

  @Override
  public MockTestOverviewResponse getMockTestOverview() {
    log.info("(getMockTestOverview)");

    Integer userId = AuthUtils.getCurrentUserId();
    log.debug("(getMockTestOverview) userId: {}", userId);

    return mockTestService.getMockTestOverview(userId);
  }
} 
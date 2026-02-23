package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.mocktest.CreateMockTestRequest;
import com.olh.vocablearning.dto.request.mocktest.SubmitMockTestRequest;
import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestOverviewResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResultResponse;
import org.springframework.data.domain.Pageable;

public interface MockTestFacadeService {

  /**
   * Create a new mock test for the authenticated user
   * @param request the create mock test request
   * @return the mock test response with questions
   */
  MockTestResponse createMockTest(CreateMockTestRequest request);

  /**
   * Submit mock test answers and get result for authenticated user
   * @param request the submit mock test request
   * @return the mock test result response
   */
  MockTestResultResponse submitMockTest(SubmitMockTestRequest request);

  /**
   * Get mock test history for authenticated user
   * @param pageable the pageable object
   * @return page of mock test history
   */
  PageResponse<MockTestHistoryResponse> getMockTestHistory(Pageable pageable);

  /**
   * Get mock test result by session ID for authenticated user
   * @param testSessionId the test session ID
   * @return the mock test result response
   */
  MockTestResultResponse getMockTestResult(Integer testSessionId);

  /**
   * Cancel an in-progress mock test for authenticated user
   * @param testSessionId the test session ID
   */
  void cancelMockTest(Integer testSessionId);

  /**
   * Get mock test overview statistics for authenticated user
   * @return the mock test overview response with statistics
   */
  MockTestOverviewResponse getMockTestOverview();
} 
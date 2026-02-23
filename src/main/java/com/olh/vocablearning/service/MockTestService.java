package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.request.mocktest.CreateMockTestRequest;
import com.olh.vocablearning.dto.request.mocktest.SubmitMockTestRequest;
import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestOverviewResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResultResponse;
import org.springframework.data.domain.Pageable;

public interface MockTestService {

  /**
   * Create a new mock test for the user
   * @param userId the user ID
   * @param request the create mock test request
   * @return the mock test response with questions
   */
  MockTestResponse createMockTest(Integer userId, CreateMockTestRequest request);

  /**
   * Submit mock test answers and get result
   * @param userId the user ID
   * @param request the submit mock test request
   * @return the mock test result response
   */
  MockTestResultResponse submitMockTest(Integer userId, SubmitMockTestRequest request);

  /**
   * Get mock test history for a user
   * @param userId the user ID
   * @param pageable the pageable object
   * @return page of mock test history
   */
  PageResponse<MockTestHistoryResponse> getMockTestHistory(Integer userId, Pageable pageable);

  /**
   * Get mock test result by session ID
   * @param userId the user ID
   * @param testSessionId the test session ID
   * @return the mock test result response
   */
  MockTestResultResponse getMockTestResult(Integer userId, Integer testSessionId);

  /**
   * Cancel an in-progress mock test
   * @param userId the user ID
   * @param testSessionId the test session ID
   */
  void cancelMockTest(Integer userId, Integer testSessionId);

  /**
   * Get mock test overview statistics for a user
   * @param userId the user ID
   * @return the mock test overview response with statistics
   */
  MockTestOverviewResponse getMockTestOverview(Integer userId);
} 
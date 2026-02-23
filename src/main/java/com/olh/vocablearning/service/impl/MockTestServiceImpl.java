package com.olh.vocablearning.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olh.vocablearning.constants.DifficultEnum;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.exercise.response.AnswerResponse;
import com.olh.vocablearning.dto.exercise.response.QuestionResponse;
import com.olh.vocablearning.dto.request.mocktest.CreateMockTestRequest;
import com.olh.vocablearning.dto.request.mocktest.SubmitMockTestRequest;
import com.olh.vocablearning.dto.response.mocktest.MockTestHistoryResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestOverviewResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResponse;
import com.olh.vocablearning.dto.response.mocktest.MockTestResultResponse;
import com.olh.vocablearning.entity.base.BaseEntity;
import com.olh.vocablearning.entity.exercise.Answer;
import com.olh.vocablearning.entity.exercise.Question;
import com.olh.vocablearning.entity.mocktest.QuestionLearningHistory;
import com.olh.vocablearning.entity.mocktest.TestSession;
import com.olh.vocablearning.entity.mocktest.TestSessionAnswer;
import com.olh.vocablearning.exception.base.BadRequestException;
import com.olh.vocablearning.exception.base.NotFoundException;
import com.olh.vocablearning.repository.QuestionRepository;
import com.olh.vocablearning.repository.mocktest.QuestionLearningHistoryRepository;
import com.olh.vocablearning.repository.mocktest.TestSessionAnswerRepository;
import com.olh.vocablearning.repository.mocktest.TestSessionRepository;
import com.olh.vocablearning.service.AnswerService;
import com.olh.vocablearning.service.MockTestService;
import com.olh.vocablearning.service.QuestionService;
import com.olh.vocablearning.service.SM2IntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MockTestServiceImpl implements MockTestService {

  private final TestSessionRepository testSessionRepository;
  private final TestSessionAnswerRepository testSessionAnswerRepository;
  private final QuestionLearningHistoryRepository questionLearningHistoryRepository;
  private final QuestionRepository questionRepository;
  private final QuestionService questionService;
  private final AnswerService answerService;
  private final SM2IntegrationService sm2IntegrationService;
  private final ObjectMapper objectMapper;

  private static final int TOTAL_QUESTIONS = 15;
  private static final int REVIEW_QUESTIONS_COUNT = 5;
  private static final int NEW_QUESTIONS_COUNT = 10;
  private static final Map<String, Double> QUESTION_DISTRIBUTION = Map.of(
        "multiple_choice", 0.40,
        "fill_in_blank", 0.30,
        "word_ordering", 0.30
  );
  private static final int TIME_LIMIT_MINUTES = 30;

  @Override
  @Transactional
  public MockTestResponse createMockTest(Integer userId, CreateMockTestRequest request) {
    log.info("(createMockTest) userId: {}, request: {}", userId, request);

    // 1. Get review questions from storage or SM-2 service
    List<Integer> reviewQuestionIds = getReviewQuestions(userId);
    log.info("(createMockTest) Found {} review questions", reviewQuestionIds.size());

    // 2. Calculate how many new questions we need to reach the total
    int actualReviewCount = reviewQuestionIds.size();
    int newQuestionsNeeded = TOTAL_QUESTIONS - actualReviewCount;

    log.info("(createMockTest) Need {} new questions (total: {}, review: {})",
          newQuestionsNeeded, TOTAL_QUESTIONS, actualReviewCount);

    // 3. Select new questions based on difficulty and distribution
    List<Question> newQuestions = selectNewQuestions(request.getDifficulty(), reviewQuestionIds, newQuestionsNeeded);
    log.info("(createMockTest) Selected {} new questions", newQuestions.size());

    // 4. Validate we have enough questions
    int totalAvailableQuestions = reviewQuestionIds.size() + newQuestions.size();
    if (totalAvailableQuestions < TOTAL_QUESTIONS) {
      log.error("(createMockTest) Not enough questions available. Need: {}, Available: {}",
            TOTAL_QUESTIONS, totalAvailableQuestions);
      throw new BadRequestException(
            String.format("Không đủ câu hỏi để tạo bài kiểm tra. Cần: %d câu, chỉ có: %d câu có sẵn.",
                  TOTAL_QUESTIONS, totalAvailableQuestions)
      );
    }

    // 5. Combine and shuffle questions
    List<Integer> allQuestionIds = new ArrayList<>(reviewQuestionIds);
    allQuestionIds.addAll(newQuestions.stream().map(BaseEntity::getId).toList());
    Collections.shuffle(allQuestionIds);

    // 6. Create test session
    TestSession testSession = TestSession.builder()
          .userId(userId)
          .selectedDifficulty(request.getDifficulty())
          .totalQuestions(TOTAL_QUESTIONS)
          .questionsSelected(serializeQuestionIds(allQuestionIds))
          .startTime(LocalDateTime.now())
          .status(TestSession.Status.IN_PROGRESS)
          .build();

    testSession = testSessionRepository.save(testSession);
    log.info("(createMockTest) Created test session: {}", testSession.getId());

    // 7. Convert to QuestionResponse with answers for mock test
    List<Question> allQuestions = questionRepository.findByIds(
          allQuestionIds.stream().toList()
    );
    Map<Integer, Question> questionMap = allQuestions.stream()
          .collect(Collectors.toMap(Question::getId, q -> q));

    List<QuestionResponse> questionResponses = allQuestionIds.stream()
          .map(questionMap::get)
          .filter(Objects::nonNull)
          .map(question -> {
            QuestionResponse questionResponse = questionService.toResponse(question);

            // Populate answers for questions that need them (multiple choice, etc.)
            if ("multiple_choice".equals(question.getQuestionType().toLowerCase())) {
              List<Answer> answers = answerService.findByQuestionId(question.getId());
              List<AnswerResponse> answerResponses = answers.stream()
                    .map(answer -> AnswerResponse.of(
                          answer.getId(),
                          answer.getQuestionId(),
                          answer.getAnswerText(),
                          false, // Don't expose correct answer in mock test
                          null,  // Don't expose explanation in mock test
                          answer.getOrderIndex(),
                          answer.getCreatedAt()
                    ))
                    .collect(Collectors.toList());
              questionResponse.setAnswers(answerResponses);
            }

            return questionResponse;
          })
          .toList();

    return MockTestResponse.builder()
          .testSessionId(testSession.getId())
          .selectedDifficulty(request.getDifficulty())
          .totalQuestions(TOTAL_QUESTIONS)
          .questions(questionResponses)
          .startTime(testSession.getStartTime())
          .timeLimit(TIME_LIMIT_MINUTES)
          .build();
  }

  @Override
  @Transactional
  public MockTestResultResponse submitMockTest(Integer userId, SubmitMockTestRequest request) {
    log.info("(submitMockTest) userId: {}, testSessionId: {}", userId, request.getTestSessionId());

    // 1. Validate test session
    TestSession testSession = testSessionRepository.findByIdAndUserId(request.getTestSessionId(), userId)
          .orElseThrow(() -> new NotFoundException("Test session not found"));

    if (testSession.getStatus() != TestSession.Status.IN_PROGRESS) {
      throw new BadRequestException("Test session is not in progress");
    }

    // 2. Save answers and calculate scores
    List<TestSessionAnswer> answers = saveAnswers(request, testSession);

    // 3. Update test session
    testSession.setEndTime(LocalDateTime.now());
    testSession.setStatus(TestSession.Status.COMPLETED);
    testSessionRepository.save(testSession);

    // 4. Update SM-2 learning progress
    updateLearningProgress(userId, answers);

    // 5. Generate result analysis
    return generateResult(testSession, answers);
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<MockTestHistoryResponse> getMockTestHistory(Integer userId, Pageable pageable) {
    log.info("(getMockTestHistory) userId: {}, pageable: {}", userId, pageable);

    Page<MockTestHistoryResponse> historyPage = testSessionRepository.findHistoryByUserId(userId, pageable);
    return PageResponse.of(
          historyPage.getContent(),
          (int) historyPage.getTotalElements(),
          historyPage.getNumber() + 1, // Page number starts from 0, so +1 for display
          historyPage.getSize(),
          historyPage.getTotalPages()
    );
  }

  @Override
  public MockTestResultResponse getMockTestResult(Integer userId, Integer testSessionId) {
    log.info("(getMockTestResult) userId: {}, testSessionId: {}", userId, testSessionId);

    TestSession testSession = testSessionRepository.findByIdAndUserId(testSessionId, userId)
          .orElseThrow(() -> new NotFoundException("Test session not found"));

    if (testSession.getStatus() != TestSession.Status.COMPLETED) {
      throw new BadRequestException("Test session is not completed yet");
    }

    List<TestSessionAnswer> answers = testSessionAnswerRepository.findByTestSessionId(testSessionId);
    return generateResult(testSession, answers);
  }

  @Override
  @Transactional
  public void cancelMockTest(Integer userId, Integer testSessionId) {
    log.info("(cancelMockTest) userId: {}, testSessionId: {}", userId, testSessionId);

    TestSession testSession = testSessionRepository.findByIdAndUserId(testSessionId, userId)
          .orElseThrow(() -> new NotFoundException("Test session not found"));

    if (testSession.getStatus() != TestSession.Status.IN_PROGRESS) {
      throw new BadRequestException("Cannot cancel completed or abandoned test");
    }

    testSession.setStatus(TestSession.Status.ABANDONED);
    testSession.setEndTime(LocalDateTime.now());
    testSessionRepository.save(testSession);
  }

  // Private helper methods

  private List<Integer> getReviewQuestions(Integer userId) {
    try {
      List<Integer> reviewQuestions = sm2IntegrationService.getReviewQuestions(userId);
      // Limit to the required count if SM-2 returns more
      if (reviewQuestions.size() > REVIEW_QUESTIONS_COUNT) {
        reviewQuestions = reviewQuestions.subList(0, REVIEW_QUESTIONS_COUNT);
      }
      log.info("(getReviewQuestions) Got {} review questions from SM-2 service", reviewQuestions.size());

      return reviewQuestions;
    } catch (Exception e) {
      log.warn("(getReviewQuestions) Failed to get from SM-2 service, falling back to database: {}", e.getMessage());

      List<Integer> reviewQuestions = questionLearningHistoryRepository.findQuestionIdsForReviewWithLimit(
            userId, LocalDateTime.now(), REVIEW_QUESTIONS_COUNT
      );
      log.info("(getReviewQuestions) Got {} review questions from database", reviewQuestions.size());

      return reviewQuestions;
    }
  }

  private List<Question> selectNewQuestions(DifficultEnum difficulty, List<Integer> excludeQuestionIds, int newQuestionsNeeded) {
    log.info("(selectNewQuestions) difficulty: {}, excludeCount: {}, newQuestionsNeeded: {}",
          difficulty, excludeQuestionIds.size(), newQuestionsNeeded);

    List<Integer> excludeIds = excludeQuestionIds.stream().toList();

    // Calculate number of questions needed for each type based on distribution
    Map<String, Integer> requiredCounts = this.calculateQuestionCounts(newQuestionsNeeded);
    log.info("(selectNewQuestions) Required counts: {}", requiredCounts);

    List<Question> selectedQuestions = new ArrayList<>();

    // Try to get questions according to the distribution
    for (Map.Entry<String, Integer> entry : requiredCounts.entrySet()) {
      String questionType = entry.getKey();
      int neededCount = entry.getValue();

      List<Question> questionsOfType = questionRepository.findByDifficultyAndQuestionTypeNotInIds(
            difficulty, questionType, excludeIds
      );

      // Shuffle to get random selection
      Collections.shuffle(questionsOfType);

      // Take up to the needed count
      int takeCount = Math.min(neededCount, questionsOfType.size());
      List<Question> selectedOfType = questionsOfType.stream()
            .limit(takeCount)
            .toList();

      selectedQuestions.addAll(selectedOfType);

      // Add the selected IDs to exclude list for next iteration
      List<Integer> newExcludeIds = selectedOfType.stream()
            .map(Question::getId)
            .toList();
      excludeIds = new ArrayList<>(excludeIds);
      excludeIds.addAll(newExcludeIds);

      log.info("(selectNewQuestions) Selected {} questions of type {} (needed: {})",
            selectedOfType.size(), questionType, neededCount);
    }

    // If we don't have enough questions with perfect distribution,
    // try to fill the remaining slots with any available questions of the given difficulty
    int stillNeeded = newQuestionsNeeded - selectedQuestions.size();
    if (stillNeeded > 0) {
      log.warn("(selectNewQuestions) Still need {} questions, trying to fill with any available questions from difficulty {}", stillNeeded, difficulty);

      List<Question> remainingQuestions = questionRepository.findByDifficultyNotInIds(difficulty, excludeIds);
      Collections.shuffle(remainingQuestions);

      List<Question> additionalQuestions = remainingQuestions.stream()
            .limit(stillNeeded)
            .toList();

      selectedQuestions.addAll(additionalQuestions);
      stillNeeded = newQuestionsNeeded - selectedQuestions.size();

      log.info("(selectNewQuestions) Added {} additional questions from difficulty {}", additionalQuestions.size(), difficulty);

      // If still not enough, try to get questions from any difficulty as last resort
      if (stillNeeded > 0) {
        log.warn("(selectNewQuestions) Still need {} questions, falling back to questions from any difficulty", stillNeeded);

        List<Integer> finalExcludeIds = selectedQuestions.stream()
              .map(Question::getId)
              .collect(Collectors.toList());
        finalExcludeIds.addAll(excludeQuestionIds.stream().toList());

        List<Question> fallbackQuestions = questionRepository.findAll().stream()
              .filter(q -> !finalExcludeIds.contains(q.getId()))
              .collect(Collectors.toList());

        Collections.shuffle(fallbackQuestions);

        List<Question> lastResortQuestions = fallbackQuestions.stream()
              .limit(stillNeeded)
              .toList();

        selectedQuestions.addAll(lastResortQuestions);

        log.info("(selectNewQuestions) Added {} questions from any difficulty as fallback", lastResortQuestions.size());
      }
    }

    log.info("(selectNewQuestions) Total selected: {} questions for difficulty {}", selectedQuestions.size(), difficulty);

    // Log final distribution statistics
    logQuestionDistribution(selectedQuestions);

    return selectedQuestions;
  }

  private Map<String, Integer> calculateQuestionCounts(int totalQuestions) {
    Map<String, Integer> counts = new HashMap<>();

    for (Map.Entry<String, Double> entry : QUESTION_DISTRIBUTION.entrySet()) {
      String type = entry.getKey();
      double percentage = entry.getValue();
      int count = (int) Math.round(totalQuestions * percentage);
      counts.put(type, count);
    }

    // Ensure total equals the required number (handle rounding differences)
    int actualTotal = counts.values().stream().mapToInt(Integer::intValue).sum();
    if (actualTotal != totalQuestions) {
      // Adjust the largest category to match the exact total
      String largestType = counts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("multiple_choice");

      int adjustment = totalQuestions - actualTotal;
      counts.put(largestType, counts.get(largestType) + adjustment);
    }

    return counts;
  }

  private void logQuestionDistribution(List<Question> questions) {
    Map<String, Long> actualDistribution = questions.stream()
          .collect(Collectors.groupingBy(Question::getQuestionType, Collectors.counting()));

    log.info("(logQuestionDistribution) Actual question distribution:");
    for (Map.Entry<String, Long> entry : actualDistribution.entrySet()) {
      double percentage = (entry.getValue() * 100.0) / questions.size();
      log.info("  - {}: {} questions ({:.1f}%)", entry.getKey(), entry.getValue(), percentage);
    }
  }

  private String serializeQuestionIds(List<Integer> questionIds) {
    try {
      return objectMapper.writeValueAsString(questionIds);
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to serialize question IDs", e);
    }
  }

  private List<Integer> deserializeQuestionIds(String questionsSelected) {
    try {
      return objectMapper.readValue(questionsSelected, new TypeReference<List<Integer>>() {});
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to deserialize question IDs", e);
    }
  }

  private List<TestSessionAnswer> saveAnswers(SubmitMockTestRequest request, TestSession testSession) {
    List<Integer> questionIds = deserializeQuestionIds(testSession.getQuestionsSelected());
    List<Question> questions = questionRepository.findByIds(
          questionIds.stream().toList()
    );
    Map<Integer, Question> questionMap = questions.stream()
          .collect(Collectors.toMap(BaseEntity::getId, q -> q));

    // Tạo map từ submitted answers để tra cứu nhanh
    Map<Integer, SubmitMockTestRequest.TestAnswerRequest> submittedAnswersMap = request.getAnswers().stream()
          .collect(Collectors.toMap(
                SubmitMockTestRequest.TestAnswerRequest::getQuestionId,
                answerReq -> answerReq
          ));

    List<TestSessionAnswer> answers = new ArrayList<>();

    // Duyệt qua TẤT CẢ câu hỏi trong test
    for (Integer questionId : questionIds) {
      Question question = questionMap.get(questionId);
      if (question == null) continue;

      SubmitMockTestRequest.TestAnswerRequest submittedAnswer = submittedAnswersMap.get(questionId);

      boolean isCorrect = false;
      Integer answerId = null;
      String userAnswer = null;
      Integer answerTime = 0;

      // Nếu user đã submit câu trả lời cho câu hỏi này
      if (submittedAnswer != null) {
        isCorrect = determineCorrectness(question, submittedAnswer);
        answerId = submittedAnswer.getAnswerId();
        userAnswer = submittedAnswer.getUserAnswer();
        answerTime = submittedAnswer.getAnswerTimeSeconds();
        
        // Đối với multiple choice, nếu userAnswer null nhưng có answerId, 
        // lấy text của đáp án đã chọn để lưu vào userAnswer
        if (userAnswer == null && answerId != null && "multiple_choice".equals(question.getQuestionType().toLowerCase())) {
          userAnswer = getAnswerTextById(answerId);
        }
      }
      // Nếu không submit thì mặc định là sai, không có câu trả lời

      TestSessionAnswer answer = TestSessionAnswer.builder()
            .testSessionId(request.getTestSessionId())
            .questionId(questionId)
            .answerId(answerId)
            .userAnswer(userAnswer)
            .isCorrect(isCorrect)
            .answerTime(answerTime)
            .questionType(mapToQuestionType(question.getQuestionType()))
            .build();

      answers.add(answer);
    }

    return testSessionAnswerRepository.saveAll(answers);
  }

  /**
   * Xác định tính đúng sai của câu trả lời dựa trên loại câu hỏi
   */
  private boolean determineCorrectness(Question question, SubmitMockTestRequest.TestAnswerRequest answerReq) {
    String questionType = question.getQuestionType();

    // Normalize question type to lowercase for consistent comparison
    String normalizedType = questionType.toLowerCase();

    switch (normalizedType) {
      case "multiple_choice":
        return checkMultipleChoiceAnswer(question, answerReq);
      case "fill_in_blank":
        return checkFillInBlankAnswer(question, answerReq);
      case "word_ordering":
        return checkWordOrderingAnswer(question, answerReq);
      default:
        log.warn("Unknown question type: {} (normalized: {})", questionType, normalizedType);
        return false;
    }
  }

  /**
   * Kiểm tra câu trả lời trắc nghiệm
   */
  private boolean checkMultipleChoiceAnswer(Question question, SubmitMockTestRequest.TestAnswerRequest answerReq) {
    if (answerReq.getAnswerId() == null) {
      return false;
    }

    // Lấy đáp án đúng của câu hỏi
    List<Answer> answers = answerService.findByQuestionId(question.getId());
    Answer correctAnswer = answers.stream()
          .filter(Answer::getIsCorrect)
          .findFirst()
          .orElse(null);

    if (correctAnswer == null) {
      log.error("No correct answer found for question: {}", question.getId());
      return false;
    }

    return answerReq.getAnswerId().equals(correctAnswer.getId());
  }

  /**
   * Kiểm tra câu trả lời điền từ
   */
  private boolean checkFillInBlankAnswer(Question question, SubmitMockTestRequest.TestAnswerRequest answerReq) {
    return checkTextBasedAnswer(question, answerReq, "fill_in_blank");
  }

  /**
   * Kiểm tra câu trả lời sắp xếp từ
   */
  private boolean checkWordOrderingAnswer(Question question, SubmitMockTestRequest.TestAnswerRequest answerReq) {
    return checkTextBasedAnswer(question, answerReq, "word_ordering");
  }

  /**
   * Logic chung cho việc kiểm tra câu trả lời dạng text (fill-in-blank và word-ordering)
   * Có thể mở rộng logic riêng cho từng loại trong tương lai
   */
  private boolean checkTextBasedAnswer(Question question, SubmitMockTestRequest.TestAnswerRequest answerReq, String questionType) {
    if (answerReq.getUserAnswer() == null || answerReq.getUserAnswer().trim().isEmpty()) {
      return false;
    }

    // Lấy đáp án đúng của câu hỏi
    List<Answer> answers = answerService.findByQuestionId(question.getId());
    Answer correctAnswer = answers.stream()
          .filter(Answer::getIsCorrect)
          .findFirst()
          .orElse(null);

    if (correctAnswer == null) {
      log.error("No correct answer found for question: {}", question.getId());

      return false;
    }

    // Normalize text để so sánh
    String userAnswer = normalizeText(answerReq.getUserAnswer());
    String correctText = normalizeText(correctAnswer.getAnswerText());

    // Có thể thêm logic riêng cho từng loại câu hỏi ở đây trong tương lai
    switch (questionType) {
      case "fill_in_blank":
        // TODO: Có thể thêm logic chấp nhận synonyms, typo tolerance
        return userAnswer.equals(correctText);
      case "word_ordering":
        // TODO: Có thể thêm logic chấp nhận thứ tự từ khác nhau nhưng vẫn đúng ngữ pháp
        return userAnswer.equals(correctText);
      default:
        return userAnswer.equals(correctText);
    }
  }

  /**
   * Normalize text để so sánh đáp án
   * - Trim khoảng trắng đầu cuối
   * - Chuyển về lowercase
   * - Loại bỏ khoảng trắng thừa giữa các từ
   * - Loại bỏ dấu câu ở cuối để tránh sai lệch với word_ordering
   */
  private String normalizeText(String text) {
    if (text == null) {
      return "";
    }

    String normalized = text.trim()
          .toLowerCase()
          .replaceAll("\\s+", " "); // Thay nhiều khoảng trắng liên tiếp bằng 1 khoảng trắng

    // Loại bỏ dấu câu ở cuối (., !, ?, :, ;) để tránh sai lệch trong word_ordering
    normalized = normalized.replaceAll("[.!?:;]+$", "");

    return normalized;
  }

  private TestSessionAnswer.QuestionType mapToQuestionType(String questionType) {
    return switch (questionType.toUpperCase()) {
      case "MULTIPLE_CHOICE" -> TestSessionAnswer.QuestionType.MULTIPLE_CHOICE;
      case "FILL_IN_BLANK" -> TestSessionAnswer.QuestionType.FILL_IN_BLANK;
      case "WORD_ORDERING" -> TestSessionAnswer.QuestionType.WORD_ORDERING;
      default -> TestSessionAnswer.QuestionType.MULTIPLE_CHOICE;
    };
  }

  private void updateLearningProgress(Integer userId, List<TestSessionAnswer> answers) {
    try {
      sm2IntegrationService.updateLearningProgress(userId, answers);
    } catch (Exception e) {
      log.error("(updateLearningProgress) Failed to update SM-2 service: {}", e.getMessage());
      // Continue without failing the whole operation
    }
  }

  private MockTestResultResponse generateResult(TestSession testSession, List<TestSessionAnswer> answers) {
    // Calculate statistics
    int totalQuestions = answers.size();
    int correctAnswers = (int) answers.stream().filter(TestSessionAnswer::getIsCorrect).count();
    int wrongAnswers = totalQuestions - correctAnswers;
    double accuracyPercentage = totalQuestions > 0 ? (correctAnswers * 100.0 / totalQuestions) : 0.0;

    Long completionTime = null;
    if (testSession.getStartTime() != null && testSession.getEndTime() != null) {
      completionTime = Duration.between(testSession.getStartTime(), testSession.getEndTime()).getSeconds();
    }

    MockTestResultResponse.TestStatistics statistics = MockTestResultResponse.TestStatistics.builder()
          .totalQuestions(totalQuestions)
          .correctAnswers(correctAnswers)
          .wrongAnswers(wrongAnswers)
          .accuracyPercentage(accuracyPercentage)
          .completionTimeSeconds(completionTime)
          .timeLimit(TIME_LIMIT_MINUTES)
          .build();

    // Analyze performance by question type
    MockTestResultResponse.TestAnalysis analysis = analyzePerformance(answers);

    // Generate recommendations
    List<MockTestResultResponse.LearningRecommendation> recommendations = generateRecommendations(analysis);

    // Build question details
    List<MockTestResultResponse.QuestionDetail> questionDetails = buildQuestionDetails(testSession, answers);

    return MockTestResultResponse.builder()
          .testSessionId(testSession.getId())
          .selectedDifficulty(testSession.getSelectedDifficulty())
          .statistics(statistics)
          .analysis(analysis)
          .recommendations(recommendations)
          .questionDetails(questionDetails)
          .completedAt(testSession.getEndTime())
          .build();
  }

  private MockTestResultResponse.TestAnalysis analyzePerformance(List<TestSessionAnswer> answers) {
    Map<TestSessionAnswer.QuestionType, List<TestSessionAnswer>> answersByType = answers.stream()
          .collect(Collectors.groupingBy(TestSessionAnswer::getQuestionType));

    List<MockTestResultResponse.QuestionTypeAnalysis> strengthsByType = new ArrayList<>();
    List<MockTestResultResponse.QuestionTypeAnalysis> weaknessesByType = new ArrayList<>();
    List<MockTestResultResponse.QuestionTypeAnalysis> averageByType = new ArrayList<>();

    for (Map.Entry<TestSessionAnswer.QuestionType, List<TestSessionAnswer>> entry : answersByType.entrySet()) {
      TestSessionAnswer.QuestionType type = entry.getKey();
      List<TestSessionAnswer> typeAnswers = entry.getValue();

      int total = typeAnswers.size();
      int correct = (int) typeAnswers.stream().filter(TestSessionAnswer::getIsCorrect).count();
      double accuracy = total > 0 ? (correct * 100.0 / total) : 0.0;

      String status;
      if (accuracy >= 80.0) {
        status = "STRENGTH";
      } else if (accuracy < 70.0) {
        status = "WEAKNESS";
      } else {
        status = "AVERAGE";
      }

      MockTestResultResponse.QuestionTypeAnalysis analysis = MockTestResultResponse.QuestionTypeAnalysis.builder()
            .questionType(type.name())
            .questionTypeDisplay(getQuestionTypeDisplay(type))
            .totalQuestions(total)
            .correctAnswers(correct)
            .accuracyPercentage(accuracy)
            .status(status)
            .build();

      switch (status) {
        case "STRENGTH" -> strengthsByType.add(analysis);
        case "WEAKNESS" -> weaknessesByType.add(analysis);
        case "AVERAGE" -> averageByType.add(analysis);
        default -> throw new IllegalStateException("Unexpected value: " + status);
      }
    }

    return MockTestResultResponse.TestAnalysis.builder()
          .strengthsByType(strengthsByType)
          .weaknessesByType(weaknessesByType)
          .averageByType(averageByType)
          .build();
  }

  private String getQuestionTypeDisplay(TestSessionAnswer.QuestionType type) {
    return switch (type) {
      case MULTIPLE_CHOICE -> "Trắc nghiệm";
      case FILL_IN_BLANK -> "Điền từ vào chỗ trống";
      case WORD_ORDERING -> "Sắp xếp từ thành câu";
    };
  }

  private List<MockTestResultResponse.LearningRecommendation> generateRecommendations(MockTestResultResponse.TestAnalysis analysis) {
    List<MockTestResultResponse.LearningRecommendation> recommendations = new ArrayList<>();

    // Generate recommendations based on weaknesses
    for (MockTestResultResponse.QuestionTypeAnalysis weakness : analysis.getWeaknessesByType()) {
      String message = generateRecommendationMessage(weakness);
      recommendations.add(MockTestResultResponse.LearningRecommendation.builder()
            .type("IMPROVEMENT")
            .message(message)
            .priority("HIGH")
            .actionable("Tập trung luyện tập thêm loại câu hỏi: " + weakness.getQuestionTypeDisplay())
            .build());
    }

    // Add general recommendations
    if (recommendations.isEmpty()) {
      recommendations.add(MockTestResultResponse.LearningRecommendation.builder()
            .type("ENCOURAGEMENT")
            .message("Bạn đã thể hiện tốt ở tất cả các loại câu hỏi!")
            .priority("LOW")
            .actionable("Tiếp tục duy trì và thử các bài kiểm tra khó hơn")
            .build());
    }

    return recommendations;
  }

  private String generateRecommendationMessage(MockTestResultResponse.QuestionTypeAnalysis weakness) {
    return String.format("Bạn cần cải thiện kỹ năng %s (%.1f%% chính xác). " +
                "Hãy dành thời gian luyện tập thêm loại câu hỏi này.",
          weakness.getQuestionTypeDisplay(), weakness.getAccuracyPercentage());
  }

  /**
   * Build chi tiết từng câu hỏi cho kết quả test
   */
  private List<MockTestResultResponse.QuestionDetail> buildQuestionDetails(
        TestSession testSession,
        List<TestSessionAnswer> answers) {

    log.info("(buildQuestionDetails) Building question details for {} answers", answers.size());

    // Lấy danh sách question IDs từ test session
    List<Integer> questionIds = deserializeQuestionIds(testSession.getQuestionsSelected());

    // Lấy thông tin câu hỏi từ DB
    List<Question> questions = questionRepository.findByIds(questionIds);
    Map<Integer, Question> questionMap = questions.stream()
          .collect(Collectors.toMap(Question::getId, q -> q));

    // Tạo map từ TestSessionAnswer để tra cứu nhanh
    Map<Integer, TestSessionAnswer> answerMap = answers.stream()
          .collect(Collectors.toMap(TestSessionAnswer::getQuestionId, a -> a));

    // Build question details theo thứ tự trong test
    List<MockTestResultResponse.QuestionDetail> questionDetails = new ArrayList<>();

    for (int i = 0; i < questionIds.size(); i++) {
      Integer questionId = questionIds.get(i);
      Question question = questionMap.get(questionId);
      TestSessionAnswer sessionAnswer = answerMap.get(questionId);

      if (question == null) {
        log.warn("Question not found: {}", questionId);
        continue;
      }

      // Lấy đáp án đúng từ DB
      String correctAnswerText = getCorrectAnswerText(question);

      // Build QuestionDetail
      MockTestResultResponse.QuestionDetail.QuestionDetailBuilder detailBuilder =
            MockTestResultResponse.QuestionDetail.builder()
                  .questionId(questionId)
                  .questionText(question.getQuestionText())
                  .questionType(question.getQuestionType())
                  .questionTypeDisplay(getQuestionTypeDisplay(mapToQuestionType(question.getQuestionType())))
                  .correctAnswer(correctAnswerText)
                  .orderIndex(i + 1)
                  .difficulty(question.getDifficulty().name())
                  .imageUrl(question.getImageUrl())
                  .audioUrl(question.getAudioUrl())
                  .explanation(question.getExplanation());

      // Set words cho word_ordering questions
      if ("word_ordering".equals(question.getQuestionType().toLowerCase())) {
        try {
          List<String> words = questionService.toResponse(question).getWords();
          detailBuilder.words(words);
        } catch (Exception e) {
          log.warn("Failed to parse words for question {}: {}", questionId, e.getMessage());
        }
      }

      // Set thông tin user answer
      if (sessionAnswer != null) {
        detailBuilder
              .userAnswer(sessionAnswer.getUserAnswer())
              .isCorrect(sessionAnswer.getIsCorrect())
              .answerTimeSeconds(sessionAnswer.getAnswerTime());
      } else {
        // Câu hỏi không được trả lời
        detailBuilder
              .userAnswer(null)
              .isCorrect(false)
              .answerTimeSeconds(0);
      }

      // Set available answers cho multiple_choice questions
      if ("multiple_choice".equals(question.getQuestionType().toLowerCase())) {
        List<Answer> answersDb = answerService.findByQuestionId(questionId);
        List<AnswerResponse> answerResponses = answersDb.stream()
              .map(answer -> AnswerResponse.of(
                    answer.getId(),
                    answer.getQuestionId(),
                    answer.getAnswerText(),
                    answer.getIsCorrect(), // Hiển thị đáp án đúng trong kết quả
                    answer.getExplanation(),
                    answer.getOrderIndex(),
                    answer.getCreatedAt()
              ))
              .collect(Collectors.toList());
        detailBuilder.availableAnswers(answerResponses);
      }

      questionDetails.add(detailBuilder.build());
    }

    log.info("(buildQuestionDetails) Built {} question details", questionDetails.size());
    return questionDetails;
  }

  /**
   * Lấy text của đáp án đúng cho một câu hỏi
   */
  private String getCorrectAnswerText(Question question) {
    List<Answer> answers = answerService.findByQuestionId(question.getId());
    return answers.stream()
          .filter(Answer::getIsCorrect)
          .findFirst()
          .map(Answer::getAnswerText)
          .orElse(null);
  }

  /**
   * Lấy text của đáp án theo ID
   */
  private String getAnswerTextById(Integer answerId) {
    try {
      Answer answer = answerService.findById(answerId);
      return answer != null ? answer.getAnswerText() : null;
    } catch (Exception e) {
      log.warn("Failed to get answer text for ID {}: {}", answerId, e.getMessage());
      return null;
    }
  }

  @Override
  @Transactional(readOnly = true)
  public MockTestOverviewResponse getMockTestOverview(Integer userId) {
    log.info("(getMockTestOverview) userId: {}", userId);

    // Lấy số bài kiểm tra đã hoàn thành
    Long completedTests = testSessionRepository.countCompletedTestsByUserId(userId);
    log.debug("(getMockTestOverview) completedTests: {}", completedTests);

    // Lấy điểm trung bình (accuracy percentage)
    Double averageScore = testSessionRepository.getAverageAccuracyByUserId(userId.longValue());
    log.debug("(getMockTestOverview) averageScore: {}", averageScore);

    // Lấy trung bình số câu đúng của mỗi bài test
    Double averageCorrectAnswers = testSessionRepository.getAverageCorrectAnswersPerTest(userId);
    log.debug("(getMockTestOverview) averageCorrectAnswers: {}", averageCorrectAnswers);

    // Lấy thời gian trung bình hoàn thành
    Double averageCompletionTime = testSessionRepository.getAverageCompletionTimeByUserId(userId);
    log.debug("(getMockTestOverview) averageCompletionTime: {}", averageCompletionTime);

    return MockTestOverviewResponse.builder()
          .completedTests(completedTests != null ? completedTests : 0L)
          .averageScore(averageScore != null ? Math.round(averageScore * 100.0) / 100.0 : 0.0) // Round to 2 decimal places
          .averageCorrectAnswers(averageCorrectAnswers != null ? Math.round(averageCorrectAnswers * 100.0) / 100.0 : 0.0) // Round to 2 decimal places
          .averageCompletionTimeSeconds(averageCompletionTime != null ? Math.round(averageCompletionTime * 100.0) / 100.0 : 0.0) // Round to 2 decimal places
          .build();
  }
} 
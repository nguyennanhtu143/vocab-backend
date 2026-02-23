package com.olh.vocablearning.facade.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olh.vocablearning.dto.common.PageResponse;
import com.olh.vocablearning.dto.exercise.request.*;
import com.olh.vocablearning.dto.exercise.response.*;
import com.olh.vocablearning.dto.response.exercise.AnswerProgressResponse;
import com.olh.vocablearning.entity.exercise.Answer;
import com.olh.vocablearning.entity.exercise.Exercise;
import com.olh.vocablearning.entity.exercise.ExerciseQuestion;
import com.olh.vocablearning.entity.exercise.Question;
import com.olh.vocablearning.facade.ExerciseFacadeService;
import com.olh.vocablearning.helper.ExerciseExcelHelper;
import com.olh.vocablearning.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExerciseFacadeServiceImpl implements ExerciseFacadeService {
  private final ExerciseService exerciseService;
  private final QuestionService questionService;
  private final AnswerService answerService;
  private final ExerciseResultService exerciseResultService;
  private final ExerciseAIGenerationService aiGenerationService;
  private final ExerciseQuestionService exerciseQuestionService;
  
  // Storage service - chỉ sử dụng Supabase Storage
  private final StorageService storageService;
  
  // Bucket names from configuration  
  private final String imagesBucket;
  private final String audiosBucket;

  public ExerciseFacadeServiceImpl(
      ExerciseService exerciseService,
      QuestionService questionService,
      AnswerService answerService,
      ExerciseResultService exerciseResultService,
      ExerciseAIGenerationService aiGenerationService,
      ExerciseQuestionService exerciseQuestionService,
      StorageService storageService,
      @Qualifier("imagesBucketName") String imagesBucket,
      @Qualifier("audiosBucketName") String audiosBucket) {
    this.exerciseService = exerciseService;
    this.questionService = questionService;
    this.answerService = answerService;
    this.exerciseResultService = exerciseResultService;
    this.aiGenerationService = aiGenerationService;
    this.exerciseQuestionService = exerciseQuestionService;
    this.storageService = storageService;
    this.imagesBucket = imagesBucket;
    this.audiosBucket = audiosBucket;
  }
  
  // Directory paths
  private final String IMAGE_DIRECTORY = "questions/images";
  private final String AUDIO_DIRECTORY = "questions/audios";

  @Override
  @Transactional
  public ExerciseResponse createExercise(
        String requestString,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    log.info("create exercise request: {}", requestString);

    ObjectMapper objectMapper = new ObjectMapper();
    CreateExerciseRequest request;
    try {
      request = objectMapper.readValue(requestString, CreateExerciseRequest.class);
      log.info("Successfully parsed request: {}", request);
    } catch (JsonProcessingException exception) {
      log.error("Failed to parse JSON request: {}", requestString, exception);
      throw new IllegalArgumentException();
    }

    return this.create(request, images, audios);
  }

  @Override
  public PageResponse<ExerciseResponse> findByFilters(ExerciseFilterRequest request, int page, int size) {
    log.info("findByFilters request: {}", request);

    Page<Exercise> exercisePage = exerciseService.findByFilters(
          request.getTopicId(),
          request.getLevelId(),
          request.getExerciseTypeId(),
          request.getSearchText(),
          PageRequest.of(page, size)
    );

    List<Exercise> exercises = exercisePage.getContent();
    List<Integer> exerciseIds = exercises.stream()
          .map(exercise -> exercise.getId().intValue())
          .collect(Collectors.toList());

    // Get statistics
    log.info("start get statistics");
    Map<Integer, Integer> attemptsMap = exerciseResultService.getAttemptsByExerciseIds(exerciseIds);
    Map<Integer, Double> averageScoresMap = exerciseResultService.getAverageScoresByExerciseIds(exerciseIds);

    List<ExerciseResponse> exerciseResponses = exercises.stream()
          .map(exercise -> {
            ExerciseResponse response = exerciseService.toResponse(exercise);
            response.setAttempts(attemptsMap.getOrDefault(exercise.getId().intValue(), 0));
            response.setAverageScore(averageScoresMap.getOrDefault(exercise.getId().intValue(), 0.0));
            return response;
          })
          .collect(Collectors.toList());

    log.info("return exercise response: {}", exerciseResponses);
    return PageResponse.of(
          exerciseResponses,
          (int) exercisePage.getTotalElements(),
          page,
          size,
          exercisePage.getTotalPages()
    );
  }

  @Override
  @Transactional
  public ExerciseResponse updateExercise(Integer id, MultipartHttpServletRequest multipartRequest) {
    log.info("update exercise in facade id: {}", id);

    String requestJson = multipartRequest.getParameter("request");
    ObjectMapper objectMapper = new ObjectMapper();
    UpdateExerciseRequest request;
    try {
      request = objectMapper.readValue(requestJson, UpdateExerciseRequest.class);
    } catch (JsonProcessingException exception) {
      throw new IllegalArgumentException();
    }

    Map<String, MultipartFile> images = new HashMap<>();
    Map<String, MultipartFile> audios = new HashMap<>();

    multipartRequest.getFileMap().forEach((key, file) -> {
      if (key.startsWith("images[")) {
        images.put(key, file);
      } else if (key.startsWith("audios[")) {
        audios.put(key, file);
      }
    });

    log.info("Received images: {}", images.keySet());
    log.info("Received audios: {}", audios.keySet());

    // 1. Update exercise basic info
    Exercise exercise = exerciseService.findById(id.longValue());
    if (request.getTitle() != null) {
      exercise.setTitle(request.getTitle());
    }
    if (request.getDescription() != null) {
      exercise.setDescription(request.getDescription());
    }
    if (request.getTopicId() != null) {
      exercise.setTopicId(request.getTopicId());
    }
    if (request.getLevelId() != null) {
      exercise.setLevelId(request.getLevelId());
    }
    if (request.getExerciseTypeId() != null) {
      exercise.setExerciseTypeId(request.getExerciseTypeId());
    }
    if (request.getTimeLimit() != null) {
      exercise.setTimeLimit(request.getTimeLimit());
    }
    if (request.getTotalQuestions() != null) {
      exercise.setTotalQuestions(request.getTotalQuestions());
    }
    if (request.getPassingScore() != null) {
      exercise.setPassingScore(request.getPassingScore());
    }
    if (request.getIsActive() != null) {
      exercise.setIsActive(request.getIsActive());
    }
    Exercise updatedExercise = exerciseService.save(exercise);

    // 2. Handle questions update
    if (request.getQuestions() != null) {
      // Get existing questions
      List<Question> existingQuestions = questionService.findByExerciseId(id);

      //index cua cau hoi
      AtomicInteger questionIndex = new AtomicInteger(1);
      Map<Integer, Question> existingQuestionMap = existingQuestions.stream()
            .collect(Collectors.toMap(Question::getId, q -> q));

      // Get question IDs from request
      Set<Integer> requestQuestionIds = request.getQuestions().stream()
            .map(UpdateQuestionRequest::getId)
            .collect(Collectors.toSet());

      // Delete questions that are not in request
      existingQuestions.stream()
            .filter(q -> !requestQuestionIds.contains(q.getId()))
            .forEach(q -> {
              if (q.getImageUrl() != null) {
                deleteFileFromUrl(q.getImageUrl(), imagesBucket);
              }
              if (q.getAudioUrl() != null) {
                deleteFileFromUrl(q.getAudioUrl(), audiosBucket);
              }
              questionService.delete(q);
            });

      // Update or create questions
      log.info("start update questions here");

      List<Question> updatedQuestions = request.getQuestions().stream()
            .map(questionRequest -> {
              Question question;
              MultipartFile imageFile = images.get("images[" + questionRequest.getOrderIndex() + "]");
              MultipartFile audioFile = audios.get("audios[" + questionRequest.getOrderIndex() + "]");

              if (questionRequest.getId() != null && existingQuestionMap.containsKey(questionRequest.getId())) {
                // Update existing question
                log.info("update question id: {}, question text: {}", questionRequest.getId(), questionRequest.getQuestionText());

                question = existingQuestionMap.get(questionRequest.getId());
                question.setQuestionText(questionRequest.getQuestionText());
                question.setExplanation(questionRequest.getExplanation());

                if (imageFile != null && !imageFile.isEmpty()) {
                  // Upload new image and delete old one
                  if (question.getImageUrl() != null) {
                    deleteFileFromUrl(question.getImageUrl(), imagesBucket);
                    log.info("Deleted old image for question {}: {}", question.getId(), question.getImageUrl());
                  }
                  question.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
                  log.info("Updated image for question {}", question.getId());
                } else if (Boolean.TRUE.equals(questionRequest.getRemoveImage()) && question.getImageUrl() != null) {
                  // Delete image if remove_image is true
                  deleteFileFromUrl(question.getImageUrl(), imagesBucket);
                  log.info("Deleted image for question {}", question.getId());
                  question.setImageUrl(null);
                }

                // Handle audio
                if (audioFile != null && !audioFile.isEmpty()) {
                  if (question.getAudioUrl() != null) {
                    deleteFileFromUrl(question.getAudioUrl(), audiosBucket);
                    log.info("Deleted old audio for question {}", question.getId());
                  }
                  question.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
                  log.info("Updated audio for question {}", question.getId());
                }
                else if (Boolean.TRUE.equals(questionRequest.getRemoveAudio()) && question.getAudioUrl() != null) {
                  deleteFileFromUrl(question.getAudioUrl(), audiosBucket);
                  log.info("Deleted audio for question {}", question.getId());
                  question.setAudioUrl(null);
                }
              } else {
                // Create new question
                question = Question.of(
                      id,
                      questionRequest.getQuestionText(),
                      questionRequest.getQuestionType(),
                      null,
                      null,
                      questionRequest.getExplanation(),
                      null,
                      questionRequest.getDifficulty(),
                      null,
                      null
                );

                // Handle new image and audio uploads
                if (imageFile != null && !imageFile.isEmpty()) {
                  question.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
                  log.info("Uploaded image for new question {}", question.getId());
                }
                if (audioFile != null && !audioFile.isEmpty()) {
                  question.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
                  log.info("Uploaded audio for new question {}", question.getId());
                }
              }
              question.setOrderIndex(questionIndex.getAndIncrement());
              Question savedQuestion = questionService.save(question);

              // Handle answers update
              if (questionRequest.getAnswers() != null) {
                // Get existing answers
                List<Answer> existingAnswers = answerService.findByQuestionId(savedQuestion.getId());
                Map<Integer, Answer> existingAnswerMap = existingAnswers.stream()
                      .collect(Collectors.toMap(Answer::getId, a -> a));

                // Get answer IDs from request
                Set<Integer> requestAnswerIds = questionRequest.getAnswers().stream()
                      .map(UpdateAnswerRequest::getId)
                      .collect(Collectors.toSet());

                // Delete answers that are not in request
                existingAnswers.stream()
                      .filter(a -> !requestAnswerIds.contains(a.getId()))
                      .forEach(answerService::delete);

                // Update or create answers
                questionRequest.getAnswers().forEach(answerRequest -> {
                  Answer answer;
                  if (answerRequest.getId() != null && existingAnswerMap.containsKey(answerRequest.getId())) {
                    log.info("update existed answer id: {}", answerRequest.getId());
                    // Update existing answer
                    answer = existingAnswerMap.get(answerRequest.getId());
                    answer.setAnswerText(answerRequest.getAnswerText());
                    answer.setIsCorrect(answerRequest.getIsCorrect());
                    answer.setExplanation(answerRequest.getExplanation());
                    answer.setOrderIndex(answerRequest.getOrderIndex());
                  } else {
                    log.info("create new answer");
                    // Create new answer
                    answer = new Answer();
                    answer.setQuestionId(savedQuestion.getId());
                    answer.setAnswerText(answerRequest.getAnswerText());
                    answer.setIsCorrect(answerRequest.getIsCorrect());
                    answer.setExplanation(answerRequest.getExplanation());
                    answer.setOrderIndex(answerRequest.getOrderIndex());
                  }
                  answerService.save(answer);
                });
              }

              return savedQuestion;
            })
            .toList();

      // Update total questions count
      updatedExercise.setTotalQuestions(updatedQuestions.size());
      updatedExercise = exerciseService.save(updatedExercise);
    }

    // 3. Convert to response
    ExerciseResponse response = exerciseService.toResponse(updatedExercise);
    List<Question> questions = questionService.findByExerciseId(id);
    response.setQuestions(questions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));

    return response;
  }

  @Override
  @Transactional
  public void deleteExercise(Integer id) {
    // 1. Get all questions for this exercise
    List<Question> questions = questionService.findByExerciseId(id);

    // 2. Delete all answers for each question
    questions.forEach(question -> {
      List<Answer> answers = answerService.findByQuestionId(question.getId());
      answers.forEach(answerService::delete);
    });

    //Delete all questions
    for (Question question : questions) {
      if (question.getImageUrl() != null) {
        deleteFileFromUrl(question.getImageUrl(), imagesBucket);
      }
      if (question.getAudioUrl() != null) {
        deleteFileFromUrl(question.getAudioUrl(), audiosBucket);
      }

      questionService.delete(question);
    }

    // 4. Delete the exercise
    exerciseService.delete(id.longValue());
  }

  @Override
  public List<ExerciseResponse> importExercises(MultipartFile file) {
    // 1. Parse Excel file
    List<CreateExerciseRequest> exerciseRequests = ExerciseExcelHelper.parseExcelFile(file);

    // 2. Create exercises
    List<ExerciseResponse> exerciseResponses = new ArrayList<>();
    for (CreateExerciseRequest request : exerciseRequests) {
      exerciseResponses.add(this.create(request, null, null));
    }
    return exerciseResponses;
  }

  @Override
  public byte[] exportExercises(List<Integer> exerciseIds) {
    log.info("export file ids: {}", exerciseIds);

    // 1. Get exercises by IDs
    List<Exercise> exercises = exerciseIds.stream()
          .map(id -> exerciseService.findById(id.longValue()))
          .collect(Collectors.toList());

    // 2. Set services for ExerciseExcelHelper
    ExerciseExcelHelper.setServices(questionService, answerService);

    // 3. Convert to Excel format
    return ExerciseExcelHelper.convertToExcel(exercises);
  }

  @Override
  public ExerciseResponse getExerciseDetail(Integer id) {
    Exercise exercise = exerciseService.findById(id.longValue());
    List<Question> questions = questionService.findByExerciseId(id);

    List<QuestionResponse> questionResponses = questions.stream()
          .map(question -> {
            List<Answer> answers = answerService.findByQuestionId(question.getId());
            List<AnswerResponse> answerResponses = answers.stream()
                  .map(answer -> AnswerResponse.of(
                        answer.getId(),
                        answer.getQuestionId(),
                        answer.getAnswerText(),
                        answer.getIsCorrect(),
                        answer.getExplanation(),
                        answer.getOrderIndex(),
                        answer.getCreatedAt()
                  ))
                  .collect(Collectors.toList());

            // Use questionService.toResponse() để handle words deserialization
            QuestionResponse questionResponse = questionService.toResponse(question);
            questionResponse.setAnswers(answerResponses);
            return questionResponse;
          })
          .collect(Collectors.toList());

    return ExerciseResponse.of(
          exercise.getId(),
          exercise.getTitle(),
          exercise.getDescription(),
          exercise.getTopicId(),
          exercise.getLevelId(),
          exercise.getExerciseTypeId(),
          exercise.getTimeLimit(),
          exercise.getTotalQuestions(),
          exercise.getPassingScore(),
          exercise.getIsActive(),
          exercise.getCreatedAt(),
          exercise.getLastUpdatedAt(),
          exercise.getCreatedBy(),
          exercise.getLastUpdatedBy(),
          questionResponses,
          null,
          null
    );
  }

  @Override
  public ExerciseStatisticsResponse getStatistics() {
    Long totalExercises = exerciseService.count();
    Long totalUsers = exerciseResultService.countTotalUsers();
    Double averageScore = exerciseResultService.getOverallAverageScore();
    if (averageScore == null) {
      averageScore = 0.0;
    }
    Double completionRate = exerciseResultService.getCompletionRate();

    return ExerciseStatisticsResponse.of(
          totalExercises,
          totalUsers,
          averageScore,
          completionRate
    );
  }

  @Override
  public List<AnswerProgressResponse> getAnswerProgressByUser(Integer userId) {
    return exerciseService.getAnswerProgressByUser(userId);
  }

  @Override
  public AIGenerateExerciseResponse generateExerciseWithAI(AIGenerateExerciseRequest request) {
    log.info("Generating exercise with AI for topic: {}, vocabularies: {}", 
             request.getTopicId(), request.getVocabularyIds().size());
    
    return aiGenerationService.generateExerciseWithAI(request);
  }

  @Override
  @Transactional
  public ExerciseResponse saveAIGeneratedExercise(AIGenerateExerciseResponse aiResponse) {
    log.info("Saving AI generated exercise: {}", aiResponse.getTitle());
    
    // Convert AI response to CreateExerciseRequest để tái sử dụng logic create
    CreateExerciseRequest createRequest = convertAIResponseToCreateRequest(aiResponse);
    
    // Sử dụng method create đã có (không có images và audios)
    return this.create(createRequest, null, null);
  }

  /**
   * Helper method để convert AIGenerateExerciseResponse thành CreateExerciseRequest
   * Điều này cho phép tái sử dụng logic tạo exercise trong method create
   */
  private CreateExerciseRequest convertAIResponseToCreateRequest(AIGenerateExerciseResponse aiResponse) {
    CreateExerciseRequest request = new CreateExerciseRequest();
    
    // Set exercise fields
    request.setTitle(aiResponse.getTitle());
    request.setDescription(aiResponse.getDescription());
    request.setTopicId(aiResponse.getTopicId());
    request.setLevelId(aiResponse.getLevelId() != null ? aiResponse.getLevelId() : mapDifficultyToLevelId(aiResponse.getDifficulty()));
    request.setExerciseTypeId(aiResponse.getExerciseTypeId() != null ? aiResponse.getExerciseTypeId() : 1); // Default type
    request.setTimeLimit(30); // Default 30 phút
    request.setTotalQuestions(aiResponse.getTotalQuestions());
    request.setPassingScore(70); // Default 70%
    request.setIsActive(false); // Theo yêu cầu: không hoạt động
    
    // Convert questions
    List<CreateQuestionRequest> questions = new ArrayList<>();
    for (int i = 0; i < aiResponse.getQuestions().size(); i++) {
      AIGeneratedQuestion aiQuestion = aiResponse.getQuestions().get(i);
      
      CreateQuestionRequest questionRequest = new CreateQuestionRequest();
      questionRequest.setQuestionText(aiQuestion.getContent());
      questionRequest.setQuestionType(mapQuestionType(aiQuestion.getType()));
      questionRequest.setDifficulty(aiResponse.getDifficulty()); // Default difficulty
      questionRequest.setExplanation(aiQuestion.getExplanation());
      questionRequest.setOrderIndex(i + 1);
      questionRequest.setImageUrl(null); // AI questions không có image/audio
      questionRequest.setAudioUrl(null);
      
      // Set words cho word_ordering questions
      if (aiQuestion.getType() == AIGeneratedQuestion.QuestionType.WORD_ORDERING) {
        questionRequest.setWords(aiQuestion.getWords());
      }
      
      // Convert answers
      List<CreateAnswerRequest> answers = new ArrayList<>();
      
      switch (aiQuestion.getType()) {
        case MULTIPLE_CHOICE -> {
          // Tạo 4 đáp án cho câu trắc nghiệm
          log.info("Processing MULTIPLE_CHOICE question. Options: {}, CorrectAnswer: {}", 
                   aiQuestion.getOptions(), aiQuestion.getCorrectAnswer());
          
          boolean hasCorrectAnswer = false;
          for (int j = 0; j < aiQuestion.getOptions().size(); j++) {
            CreateAnswerRequest answerRequest = new CreateAnswerRequest();
            String optionText = aiQuestion.getOptions().get(j);
            String correctAnswer = aiQuestion.getCorrectAnswer();
            
            // Loại bỏ prefix "A. ", "B. ", "C. ", "D. " từ optionText
            String cleanOptionText = cleanOptionText(optionText);
            answerRequest.setAnswerText(cleanOptionText);
            
            // Cải thiện logic so sánh đáp án đúng
            boolean isCorrect = isCorrectAnswer(optionText, correctAnswer);
            answerRequest.setIsCorrect(isCorrect);
            answerRequest.setExplanation(aiQuestion.getExplanation());
            answerRequest.setOrderIndex(j + 1);
            answers.add(answerRequest);
            
            if (isCorrect) {
              hasCorrectAnswer = true;
              log.info("Found correct answer at index {}: '{}'", j, cleanOptionText);
            }
          }
          
          // Đảm bảo có ít nhất 1 đáp án đúng - nếu không có thì đánh dấu đáp án đầu tiên
          if (!hasCorrectAnswer && !answers.isEmpty()) {
            log.warn("No correct answer found for multiple choice question. Setting first option as correct.");
            answers.get(0).setIsCorrect(true);
          }
        }
        case FILL_IN_BLANK -> {
          // Tạo 1 đáp án đúng cho câu điền từ
          CreateAnswerRequest answerRequest = new CreateAnswerRequest();
          answerRequest.setAnswerText(aiQuestion.getCorrectAnswer());
          answerRequest.setIsCorrect(true);
          answerRequest.setExplanation(aiQuestion.getExplanation());
          answerRequest.setOrderIndex(1);
          answers.add(answerRequest);
        }
        case WORD_ORDERING -> {
          // Tạo 1 đáp án đúng cho câu sắp xếp từ
          CreateAnswerRequest answerRequest = new CreateAnswerRequest();
          // Chuẩn hóa correctAnswer để loại bỏ dấu câu ở cuối, đảm bảo nhất quán với words
          String normalizedCorrectAnswer = normalizeWordOrderingAnswer(aiQuestion.getCorrectAnswer());
          answerRequest.setAnswerText(normalizedCorrectAnswer);
          answerRequest.setIsCorrect(true);
          answerRequest.setExplanation(aiQuestion.getExplanation());
          answerRequest.setOrderIndex(1);
          answers.add(answerRequest);
        }
      }
      
      questionRequest.setAnswers(answers);
      questions.add(questionRequest);
    }
    
    request.setQuestions(questions);
    return request;
  }

  private String mapQuestionType(AIGeneratedQuestion.QuestionType aiType) {
    return switch (aiType) {
      case MULTIPLE_CHOICE -> "multiple_choice";
      case FILL_IN_BLANK -> "fill_in_blank";
      case WORD_ORDERING -> "word_ordering";
    };
  }

  /**
   * Loại bỏ prefix "A. ", "B. ", "C. ", "D. " từ đầu optionText
   */
  private String cleanOptionText(String optionText) {
    if (optionText == null) {
      return null;
    }
    
    String trimmed = optionText.trim();
    // Kiểm tra pattern "X. " ở đầu chuỗi (X là chữ cái)
    if (trimmed.length() >= 3 && 
        Character.isLetter(trimmed.charAt(0)) && 
        trimmed.charAt(1) == '.' && 
        trimmed.charAt(2) == ' ') {
      return trimmed.substring(3).trim();
    }
    
    return trimmed;
  }

  /**
   * Chuẩn hóa đáp án cho word_ordering để đảm bảo tính nhất quán với words list
   * Loại bỏ dấu câu ở cuối câu
   */
  private String normalizeWordOrderingAnswer(String answer) {
    if (answer == null) {
      return null;
    }
    
    String trimmed = answer.trim();
    // Loại bỏ dấu câu ở cuối (., !, ?, :, ;) để tránh sai lệch với words list
    return trimmed.replaceAll("[.!?:;]+$", "");
  }

  /**
   * So sánh đáp án một cách đáng tin cậy, xử lý null, whitespace và case sensitivity
   * Hỗ trợ so sánh "D" với "D. implemented" và "pencil" với "A. pencil"
   */
  private boolean isCorrectAnswer(String optionText, String correctAnswer) {
    if (optionText == null && correctAnswer == null) {
      return true;
    }
    if (optionText == null || correctAnswer == null) {
      return false;
    }
    
    // Normalize cả hai string: trim whitespace và convert về lowercase
    String normalizedOption = optionText.trim().toLowerCase();
    String normalizedCorrect = correctAnswer.trim().toLowerCase();
    
    // Kiểm tra exact match trước
    if (normalizedOption.equals(normalizedCorrect)) {
      return true;
    }
    
    // Lấy phần clean text (không có prefix A., B., C., D.)
    String cleanOption = cleanOptionText(optionText).toLowerCase();
    String cleanCorrect = cleanOptionText(correctAnswer).toLowerCase();
    
    // So sánh clean text
    if (cleanOption.equals(cleanCorrect)) {
      return true;
    }
    
    // Trường hợp correctAnswer là chữ cái đơn (A, B, C, D) và option có format "A. text"
    if (normalizedCorrect.length() == 1 && Character.isLetter(normalizedCorrect.charAt(0))) {
      if (normalizedOption.startsWith(normalizedCorrect + ".")) {
        return true;
      }
    }
    
    // Trường hợp ngược lại: option là chữ cái đơn và correctAnswer có format "A. text"
    if (normalizedOption.length() == 1 && Character.isLetter(normalizedOption.charAt(0))) {
      if (normalizedCorrect.startsWith(normalizedOption + ".")) {
        return true;
      }
    }
    
    // Trường hợp correctAnswer là clean text và option có prefix
    if (cleanOption.equals(normalizedCorrect)) {
      return true;
    }
    
    // Trường hợp correctAnswer có prefix và option là clean text  
    if (normalizedOption.equals(cleanCorrect)) {
      return true;
    }
    
    return false;
  }

  /**
   * Map difficulty string từ AI response thành levelId
   * EASY -> 1, MEDIUM -> 2, HARD -> 3
   */
  private Integer mapDifficultyToLevelId(String difficulty) {
    if (difficulty == null) {
      return 1; // Default level
    }
    
    // Check difficulty string contains key words
    String difficultyUpper = difficulty.toUpperCase();
    if (difficultyUpper.contains("EASY") || difficultyUpper.contains("DỄ")) {
      return 1;
    } else if (difficultyUpper.contains("MEDIUM") || difficultyUpper.contains("TRUNG BÌNH")) {
      return 2;
    } else if (difficultyUpper.contains("HARD") || difficultyUpper.contains("KHÓ")) {
      return 3;
    }
    
    return 1; // Default level nếu không match
  }

  private ExerciseResponse create(
        CreateExerciseRequest request,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    // Create exercise
    final Exercise exercise = exerciseService.toEntity(request);
    final Exercise savedExercise = exerciseService.save(exercise);

    log.info("start create question");
    // Create questions and answers
    List<Question> questions = new ArrayList<>();
    if (request.getQuestions() != null) {
      // Convert lists to maps for easier lookup
      for (int i = 0; i < request.getQuestions().size(); i++) {
        CreateQuestionRequest questionRequest = request.getQuestions().get(i);

        // Get files from maps using question index
        MultipartFile imageFile = images != null ? images.get("images[" + (i+1) + "]") : null;
        MultipartFile audioFile = audios != null ? audios.get("audios[" + (i+1) + "]") : null;

        // Upload file
        if (imageFile != null && !imageFile.isEmpty()) {
          questionRequest.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
          log.info("upload image: {}", imageFile.getOriginalFilename());
        } else {
          log.info("question {} has no image", questionRequest.getOrderIndex());
        }

        if (audioFile != null && !audioFile.isEmpty()) {
          questionRequest.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
          log.info("upload audio: {}", audioFile.getOriginalFilename());
        } else {
          log.info("question {} has no audio", questionRequest.getOrderIndex());

        }

        final Question savedQuestion = questionService.save(
              questionService.toEntity(savedExercise.getId().intValue(), questionRequest)
        );

        // Create answers for each question
        if (questionRequest.getAnswers() != null) {
          questionRequest.getAnswers().forEach(answerRequest -> {
            final Answer answer = answerService.toEntity(savedQuestion.getId(), answerRequest);
            answerService.save(answer);
          });
        }

        questions.add(savedQuestion);
      }
    }

    // Convert to response
    ExerciseResponse response = exerciseService.toResponse(savedExercise);
    response.setQuestions(questions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));

    return response;
  }

  /**
   * Helper method to delete file from URL
   * Extract file path from Supabase URL and delete from storage
   */
  private void deleteFileFromUrl(String fileUrl, String bucketName) {
    try {
      if (fileUrl == null || fileUrl.isEmpty()) {
        return;
      }
      
      // For Supabase URLs, extract path after /storage/v1/object/public/{bucket}/
      if (fileUrl.contains("/storage/v1/object/public/")) {
        String prefix = "/storage/v1/object/public/" + bucketName + "/";
        int startIndex = fileUrl.indexOf(prefix);
        if (startIndex != -1) {
          String filePath = fileUrl.substring(startIndex + prefix.length());
          storageService.deleteFile(bucketName, filePath);
          log.info("Deleted file from Supabase: {}", filePath);
        }
      } else {
        log.warn("Unknown file URL format, unable to delete: {}", fileUrl);
      }
    } catch (Exception e) {
      log.error("Error deleting file from URL: {}", fileUrl, e);
    }
  }

  // ==================== MANY-TO-MANY RELATIONSHIP METHODS ====================

  @Override
  @Transactional
  public ExerciseResponse createExerciseWithManyToMany(
        String requestString,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    log.info("create exercise with many-to-many relationship request: {}", requestString);

    ObjectMapper objectMapper = new ObjectMapper();
    CreateExerciseRequest request;
    try {
      request = objectMapper.readValue(requestString, CreateExerciseRequest.class);
      log.info("Successfully parsed request: {}", request);
    } catch (JsonProcessingException exception) {
      log.error("Failed to parse JSON request: {}", requestString, exception);
      throw new IllegalArgumentException();
    }

    return this.createWithManyToMany(request, images, audios);
  }

  @Override
  @Transactional
  public ExerciseResponse updateExerciseWithManyToMany(Integer id, MultipartHttpServletRequest multipartRequest) {
    log.info("update exercise with many-to-many relationship in facade id: {}", id);

    String requestJson = multipartRequest.getParameter("request");
    ObjectMapper objectMapper = new ObjectMapper();
    UpdateExerciseRequest request;
    try {
      request = objectMapper.readValue(requestJson, UpdateExerciseRequest.class);
    } catch (JsonProcessingException exception) {
      throw new IllegalArgumentException();
    }

    Map<String, MultipartFile> images = new HashMap<>();
    Map<String, MultipartFile> audios = new HashMap<>();

    multipartRequest.getFileMap().forEach((key, file) -> {
      if (key.startsWith("images[")) {
        images.put(key, file);
      } else if (key.startsWith("audios[")) {
        audios.put(key, file);
      }
    });

    log.info("Received images: {}", images.keySet());
    log.info("Received audios: {}", audios.keySet());

    return this.updateWithManyToMany(id, request, images, audios);
  }

  /**
   * Create exercise with many-to-many relationship between exercise and questions
   * Questions are created independently and linked to exercise via exercise_question table
   */
  private ExerciseResponse createWithManyToMany(
        CreateExerciseRequest request,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    // 1. Create exercise first
    Exercise savedExercise = createExerciseEntity(request);
    
    // 2. Create questions and their relationships
    List<Question> createdQuestions = createQuestionsForExercise(request, images, audios);
    
    // 3. Create many-to-many relationships for new questions
    createExerciseQuestionRelationships(savedExercise.getId().intValue(), createdQuestions);
    
    // 4. Link existing questions if provided
    if (request.getExistingQuestionIds() != null && !request.getExistingQuestionIds().isEmpty()) {
      linkExistingQuestionsToExercise(savedExercise.getId().intValue(), request.getExistingQuestionIds());
    }
    
    // 5. Calculate total questions (new + existing)
    int totalQuestions = createdQuestions.size() + 
          (request.getExistingQuestionIds() != null ? request.getExistingQuestionIds().size() : 0);
    
    // 6. Update exercise total questions count
    updateExerciseQuestionCount(savedExercise, totalQuestions);
    
    // 7. Convert to response with all questions (new + existing)
    return buildExerciseResponseWithAllQuestions(savedExercise, createdQuestions, request.getExistingQuestionIds());
  }

  /**
   * Update exercise with many-to-many relationship
   * Handles creation, update, and deletion of questions and their relationships
   */
  private ExerciseResponse updateWithManyToMany(
        Integer exerciseId,
        UpdateExerciseRequest request,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    // 1. Update exercise basic info
    Exercise exercise = updateExerciseBasicInfo(exerciseId, request);
    
    // 2. Handle questions update with many-to-many relationship
    int totalQuestions = 0;
    if (request.getQuestions() != null) {
      List<Question> updatedQuestions = updateQuestionsForExercise(exerciseId, request, images, audios);
      totalQuestions += updatedQuestions.size();
    }
    
    // 3. Link existing questions if provided
    if (request.getExistingQuestionIds() != null && !request.getExistingQuestionIds().isEmpty()) {
      linkExistingQuestionsToExercise(exerciseId, request.getExistingQuestionIds());
      totalQuestions += request.getExistingQuestionIds().size();
    }
    
    // 4. Update exercise total questions count
    updateExerciseQuestionCount(exercise, totalQuestions);
    
    Exercise updatedExercise = exerciseService.save(exercise);
    
    // 5. Convert to response with all questions
    return buildExerciseResponseWithAllQuestionsForUpdate(updatedExercise, exerciseId, request.getExistingQuestionIds());
  }

  // ==================== HELPER METHODS FOR CREATE ====================

  private Exercise createExerciseEntity(CreateExerciseRequest request) {
    final Exercise exercise = exerciseService.toEntity(request);
    final Exercise savedExercise = exerciseService.save(exercise);
    log.info("Created exercise with id: {}", savedExercise.getId());
    return savedExercise;
  }

  private List<Question> createQuestionsForExercise(
        CreateExerciseRequest request,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    List<Question> createdQuestions = new ArrayList<>();
    
    if (request.getQuestions() != null) {
      for (int i = 0; i < request.getQuestions().size(); i++) {
        CreateQuestionRequest questionRequest = request.getQuestions().get(i);
        
        // Upload files for question
        uploadQuestionFiles(questionRequest, images, audios, i + 1);
        
        // Create question without exercise_id
        Question question = createQuestionEntity(questionRequest);
        
        // Create answers for the question
        createAnswersForQuestion(questionRequest, question.getId());
        
        createdQuestions.add(question);
      }
    }
    
    return createdQuestions;
  }

  private void uploadQuestionFiles(
        CreateQuestionRequest questionRequest,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios,
        int questionIndex
  ) {
    MultipartFile imageFile = images != null ? images.get("images[" + questionIndex + "]") : null;
    MultipartFile audioFile = audios != null ? audios.get("audios[" + questionIndex + "]") : null;

    if (imageFile != null && !imageFile.isEmpty()) {
      questionRequest.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
      log.info("upload image: {}", imageFile.getOriginalFilename());
    }

    if (audioFile != null && !audioFile.isEmpty()) {
      questionRequest.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
      log.info("upload audio: {}", audioFile.getOriginalFilename());
    }
  }

  private Question createQuestionEntity(CreateQuestionRequest questionRequest) {
    Question question = questionService.toEntity(null, questionRequest);
    question.setExerciseId(null); // Ensure no exercise_id is set
    final Question savedQuestion = questionService.save(question);
    log.info("Created question with id: {}", savedQuestion.getId());
    return savedQuestion;
  }

  private void createAnswersForQuestion(CreateQuestionRequest questionRequest, Integer questionId) {
    if (questionRequest.getAnswers() != null) {
      questionRequest.getAnswers().forEach(answerRequest -> {
        final Answer answer = answerService.toEntity(questionId, answerRequest);
        answerService.save(answer);
      });
    }
  }

  private void createExerciseQuestionRelationships(Integer exerciseId, List<Question> questions) {
    List<ExerciseQuestion> exerciseQuestions = questions.stream()
          .map(question -> ExerciseQuestion.from(exerciseId, question.getId()))
          .collect(Collectors.toList());

    if (!exerciseQuestions.isEmpty()) {
      exerciseQuestionService.saveAll(exerciseQuestions);
      log.info("Created {} exercise-question relationships", exerciseQuestions.size());
    }
  }

  /**
   * Link existing questions to the exercise via exercise_question table
   */
  private void linkExistingQuestionsToExercise(Integer exerciseId, List<Integer> existingQuestionIds) {
    // Validate that all question IDs exist
    List<Question> existingQuestions = questionService.findByIds(existingQuestionIds);
    if (existingQuestions.size() != existingQuestionIds.size()) {
      List<Integer> foundIds = existingQuestions.stream()
            .map(Question::getId)
            .toList();
      List<Integer> missingIds = existingQuestionIds.stream()
            .filter(id -> !foundIds.contains(id))
            .toList();
      throw new RuntimeException("Question IDs not found: " + missingIds);
    }

    // Create relationships for existing questions
    List<ExerciseQuestion> existingExerciseQuestions = existingQuestionIds.stream()
          .map(questionId -> ExerciseQuestion.from(exerciseId, questionId))
          .collect(Collectors.toList());

    if (!existingExerciseQuestions.isEmpty()) {
      exerciseQuestionService.saveAll(existingExerciseQuestions);
      log.info("Linked {} existing questions to exercise", existingExerciseQuestions.size());
    }
  }

  // ==================== HELPER METHODS FOR UPDATE ====================

  private Exercise updateExerciseBasicInfo(Integer exerciseId, UpdateExerciseRequest request) {
    Exercise exercise = exerciseService.findById(exerciseId.longValue());
    
    if (request.getTitle() != null) {
      exercise.setTitle(request.getTitle());
    }
    if (request.getDescription() != null) {
      exercise.setDescription(request.getDescription());
    }
    if (request.getTopicId() != null) {
      exercise.setTopicId(request.getTopicId());
    }
    if (request.getLevelId() != null) {
      exercise.setLevelId(request.getLevelId());
    }
    if (request.getExerciseTypeId() != null) {
      exercise.setExerciseTypeId(request.getExerciseTypeId());
    }
    if (request.getTimeLimit() != null) {
      exercise.setTimeLimit(request.getTimeLimit());
    }
    if (request.getPassingScore() != null) {
      exercise.setPassingScore(request.getPassingScore());
    }
    if (request.getIsActive() != null) {
      exercise.setIsActive(request.getIsActive());
    }
    
    return exercise;
  }

  private List<Question> updateQuestionsForExercise(
        Integer exerciseId,
        UpdateExerciseRequest request,
        Map<String, MultipartFile> images,
        Map<String, MultipartFile> audios
  ) {
    // Get existing question IDs for this exercise
    List<Integer> existingQuestionIds = exerciseQuestionService.findQuestionIdsByExerciseId(exerciseId);
    Set<Integer> existingQuestionIdSet = new HashSet<>(existingQuestionIds);

    // Get question IDs from request
    Set<Integer> requestQuestionIds = request.getQuestions().stream()
          .map(UpdateQuestionRequest::getId)
          .filter(Objects::nonNull)
          .collect(Collectors.toSet());

    // Remove questions that are no longer in this exercise
    removeQuestionsFromExercise(exerciseId, existingQuestionIdSet, requestQuestionIds);

    // Process questions (create new or update existing)
    List<Question> updatedQuestions = new ArrayList<>();
    List<ExerciseQuestion> newRelationships = new ArrayList<>();

    for (int i = 0; i < request.getQuestions().size(); i++) {
      UpdateQuestionRequest questionRequest = request.getQuestions().get(i);
      MultipartFile imageFile = images.get("images[" + questionRequest.getOrderIndex() + "]");
      MultipartFile audioFile = audios.get("audios[" + questionRequest.getOrderIndex() + "]");

      Question question = processQuestionUpdate(questionRequest, imageFile, audioFile, existingQuestionIdSet);
      Question savedQuestion = questionService.save(question);

      // Handle answers
      updateAnswersForQuestion(questionRequest, savedQuestion.getId());

      updatedQuestions.add(savedQuestion);
      newRelationships.add(ExerciseQuestion.from(exerciseId, savedQuestion.getId()));
    }

    // Save all new relationships
    if (!newRelationships.isEmpty()) {
      exerciseQuestionService.saveAll(newRelationships);
      log.info("Created/Updated {} exercise-question relationships", newRelationships.size());
    }

    return updatedQuestions;
  }

  private void removeQuestionsFromExercise(
        Integer exerciseId,
        Set<Integer> existingQuestionIdSet,
        Set<Integer> requestQuestionIds
  ) {
    Set<Integer> questionsToRemove = existingQuestionIdSet.stream()
          .filter(id -> !requestQuestionIds.contains(id))
          .collect(Collectors.toSet());

    if (!questionsToRemove.isEmpty()) {
      List<ExerciseQuestion> relationshipsToDelete = questionsToRemove.stream()
            .map(questionId -> ExerciseQuestion.from(exerciseId, questionId))
            .collect(Collectors.toList());
      
      exerciseQuestionService.deleteAll(relationshipsToDelete);
      log.info("Removed {} question relationships from exercise (questions not deleted)", questionsToRemove.size());
    }
  }

  private Question processQuestionUpdate(
        UpdateQuestionRequest questionRequest,
        MultipartFile imageFile,
        MultipartFile audioFile,
        Set<Integer> existingQuestionIdSet
  ) {
    Question question;

    if (questionRequest.getId() != null && existingQuestionIdSet.contains(questionRequest.getId())) {
      // Update existing question that belongs to this exercise
      question = updateExistingQuestion(questionRequest, imageFile, audioFile);
    } else {
      // Create new question
      question = createNewQuestionForUpdate(questionRequest, imageFile, audioFile);
    }

    question.setOrderIndex(questionRequest.getOrderIndex());
    return question;
  }

  private Question updateExistingQuestion(
        UpdateQuestionRequest questionRequest,
        MultipartFile imageFile,
        MultipartFile audioFile
  ) {
    Question question = questionService.findById(questionRequest.getId());
    question.setQuestionText(questionRequest.getQuestionText());
    question.setExplanation(questionRequest.getExplanation());

    // Handle image update
    updateQuestionImage(question, questionRequest, imageFile);

    // Handle audio update
    updateQuestionAudio(question, questionRequest, audioFile);

    return question;
  }

  private void updateQuestionImage(Question question, UpdateQuestionRequest questionRequest, MultipartFile imageFile) {
    if (imageFile != null && !imageFile.isEmpty()) {
      if (question.getImageUrl() != null) {
        deleteFileFromUrl(question.getImageUrl(), imagesBucket);
      }
      question.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
    } else if (Boolean.TRUE.equals(questionRequest.getRemoveImage()) && question.getImageUrl() != null) {
      deleteFileFromUrl(question.getImageUrl(), imagesBucket);
      question.setImageUrl(null);
    }
  }

  private void updateQuestionAudio(Question question, UpdateQuestionRequest questionRequest, MultipartFile audioFile) {
    if (audioFile != null && !audioFile.isEmpty()) {
      if (question.getAudioUrl() != null) {
        deleteFileFromUrl(question.getAudioUrl(), audiosBucket);
      }
      question.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
    } else if (Boolean.TRUE.equals(questionRequest.getRemoveAudio()) && question.getAudioUrl() != null) {
      deleteFileFromUrl(question.getAudioUrl(), audiosBucket);
      question.setAudioUrl(null);
    }
  }

  private Question createNewQuestionForUpdate(
        UpdateQuestionRequest questionRequest,
        MultipartFile imageFile,
        MultipartFile audioFile
  ) {
    Question question = Question.of(
          null, // exercise_id will be null for many-to-many
          questionRequest.getQuestionText(),
          questionRequest.getQuestionType(),
          null,
          null,
          questionRequest.getExplanation(),
          null,
          questionRequest.getDifficulty(),
          null,
          null
    );

    // Handle new file uploads
    if (imageFile != null && !imageFile.isEmpty()) {
      question.setImageUrl(storageService.uploadFile(imageFile, imagesBucket, IMAGE_DIRECTORY));
    }
    if (audioFile != null && !audioFile.isEmpty()) {
      question.setAudioUrl(storageService.uploadFile(audioFile, audiosBucket, AUDIO_DIRECTORY));
    }

    return question;
  }

  private void updateAnswersForQuestion(UpdateQuestionRequest questionRequest, Integer questionId) {
    if (questionRequest.getAnswers() != null) {
      // Get existing answers
      List<Answer> existingAnswers = answerService.findByQuestionId(questionId);
      Map<Integer, Answer> existingAnswerMap = existingAnswers.stream()
            .collect(Collectors.toMap(Answer::getId, a -> a));

      // Get answer IDs from request
      Set<Integer> requestAnswerIds = questionRequest.getAnswers().stream()
            .map(UpdateAnswerRequest::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

      // Delete answers that are not in request
      existingAnswers.stream()
            .filter(a -> !requestAnswerIds.contains(a.getId()))
            .forEach(answerService::delete);

      // Update or create answers
      questionRequest.getAnswers().forEach(answerRequest -> {
        Answer answer = processAnswerUpdate(answerRequest, existingAnswerMap, questionId);
        answerService.save(answer);
      });
    }
  }

  private Answer processAnswerUpdate(
        UpdateAnswerRequest answerRequest,
        Map<Integer, Answer> existingAnswerMap,
        Integer questionId
  ) {
    Answer answer;
    if (answerRequest.getId() != null && existingAnswerMap.containsKey(answerRequest.getId())) {
      // Update existing answer
      answer = existingAnswerMap.get(answerRequest.getId());
      answer.setAnswerText(answerRequest.getAnswerText());
      answer.setIsCorrect(answerRequest.getIsCorrect());
      answer.setExplanation(answerRequest.getExplanation());
      answer.setOrderIndex(answerRequest.getOrderIndex());
    } else {
      // Create new answer
      answer = new Answer();
      answer.setQuestionId(questionId);
      answer.setAnswerText(answerRequest.getAnswerText());
      answer.setIsCorrect(answerRequest.getIsCorrect());
      answer.setExplanation(answerRequest.getExplanation());
      answer.setOrderIndex(answerRequest.getOrderIndex());
    }
    return answer;
  }

  // ==================== COMMON HELPER METHODS ====================

  private void updateExerciseQuestionCount(Exercise exercise, int questionCount) {
    exercise.setTotalQuestions(questionCount);
    exerciseService.save(exercise);
  }

  private ExerciseResponse buildExerciseResponse(Exercise exercise, List<Question> questions) {
    ExerciseResponse response = exerciseService.toResponse(exercise);
    response.setQuestions(questions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));
    return response;
  }

  /**
   * Build exercise response with both new and existing questions
   */
  private ExerciseResponse buildExerciseResponseWithAllQuestions(
        Exercise exercise, 
        List<Question> newQuestions, 
        List<Integer> existingQuestionIds
  ) {
    ExerciseResponse response = exerciseService.toResponse(exercise);
    
    List<QuestionResponse> allQuestionResponses = new ArrayList<>();
    
    // Add new questions
    allQuestionResponses.addAll(newQuestions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));
    
    // Add existing questions if provided
    if (existingQuestionIds != null && !existingQuestionIds.isEmpty()) {
      List<Question> existingQuestions = questionService.findByIds(existingQuestionIds);
      allQuestionResponses.addAll(existingQuestions.stream()
            .map(questionService::toResponse)
            .collect(Collectors.toList()));
    }
    
    response.setQuestions(allQuestionResponses);
    return response;
  }

  private ExerciseResponse buildExerciseResponseWithAllQuestionsForUpdate(
        Exercise exercise,
        Integer exerciseId,
        List<Integer> existingQuestionIds
  ) {
    ExerciseResponse response = exerciseService.toResponse(exercise);
    
    // Get questions through many-to-many relationship - optimized with single query
    List<Integer> questionIds = exerciseQuestionService.findQuestionIdsByExerciseId(exerciseId);
    List<Question> questions = questionService.findByIds(questionIds);
    
    // Add existing questions if provided and not already linked
    if (existingQuestionIds != null && !existingQuestionIds.isEmpty()) {
      List<Question> existingQuestions = questionService.findByIds(existingQuestionIds);
      questions.addAll(existingQuestions);
    }
    
    response.setQuestions(questions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));

    return response;
  }

  // ==================== ADDITIONAL MANY-TO-MANY METHODS ====================

  @Override
  public PageResponse<ExerciseResponse> findByFiltersWithManyToMany(ExerciseFilterRequest request, int page, int size) {
    log.info("findByFiltersWithManyToMany request: {}", request);

    Page<Exercise> exercisePage = exerciseService.findByFilters(
          request.getTopicId(),
          request.getLevelId(),
          request.getExerciseTypeId(),
          request.getSearchText(),
          PageRequest.of(page, size)
    );

    List<Exercise> exercises = exercisePage.getContent();
    List<Integer> exerciseIds = exercises.stream()
          .map(exercise -> exercise.getId().intValue())
          .collect(Collectors.toList());

    // Get statistics
    log.info("start get statistics");
    Map<Integer, Integer> attemptsMap = exerciseResultService.getAttemptsByExerciseIds(exerciseIds);
    Map<Integer, Double> averageScoresMap = exerciseResultService.getAverageScoresByExerciseIds(exerciseIds);

    // Get all question IDs for all exercises in one batch
    Map<Integer, List<Integer>> exerciseQuestionIdsMap = new HashMap<>();
    for (Integer exerciseId : exerciseIds) {
      List<Integer> questionIds = exerciseQuestionService.findQuestionIdsByExerciseId(exerciseId);
      exerciseQuestionIdsMap.put(exerciseId, questionIds);
    }

    // Get all unique question IDs
    List<Integer> allQuestionIds = exerciseQuestionIdsMap.values().stream()
          .flatMap(List::stream)
          .distinct()
          .collect(Collectors.toList());

    // Fetch all questions in one query
    List<Question> allQuestions = questionService.findByIds(allQuestionIds);
    Map<Integer, Question> questionMap = allQuestions.stream()
          .collect(Collectors.toMap(Question::getId, q -> q));

    List<ExerciseResponse> exerciseResponses = exercises.stream()
          .map(exercise -> {
            ExerciseResponse response = exerciseService.toResponse(exercise);
            response.setAttempts(attemptsMap.getOrDefault(exercise.getId().intValue(), 0));
            response.setAverageScore(averageScoresMap.getOrDefault(exercise.getId().intValue(), 0.0));
            
            // Get questions for this exercise from the pre-fetched map
            List<Integer> questionIds = exerciseQuestionIdsMap.get(exercise.getId().intValue());
            List<Question> questions = questionIds.stream()
                  .map(questionMap::get)
                  .filter(Objects::nonNull)
                  .toList();
            
            response.setQuestions(questions.stream()
                  .map(questionService::toResponse)
                  .collect(Collectors.toList()));
            
            return response;
          })
          .collect(Collectors.toList());

    log.info("return exercise response with many-to-many: {}", exerciseResponses);
    return PageResponse.of(
          exerciseResponses,
          (int) exercisePage.getTotalElements(),
          page,
          size,
          exercisePage.getTotalPages()
    );
  }

  @Override
  public ExerciseResponse getExerciseDetailWithManyToMany(Integer id) {
    log.info("Get exercise detail with many-to-many relationship, id: {}", id);
    
    Exercise exercise = exerciseService.findById(id.longValue());
    
    // Get questions through many-to-many relationship - optimized with single query
    List<Integer> questionIds = exerciseQuestionService.findQuestionIdsByExerciseId(id);
    List<Question> questions = questionService.findByIds(questionIds);

    List<QuestionResponse> questionResponses = questions.stream()
          .map(question -> {
            List<Answer> answers = answerService.findByQuestionId(question.getId());
            List<AnswerResponse> answerResponses = answers.stream()
                  .map(answer -> AnswerResponse.of(
                        answer.getId(),
                        answer.getQuestionId(),
                        answer.getAnswerText(),
                        answer.getIsCorrect(),
                        answer.getExplanation(),
                        answer.getOrderIndex(),
                        answer.getCreatedAt()
                  ))
                  .collect(Collectors.toList());

            // Use questionService.toResponse() để handle words deserialization
            QuestionResponse questionResponse = questionService.toResponse(question);
            questionResponse.setAnswers(answerResponses);
            return questionResponse;
          })
          .collect(Collectors.toList());

    return ExerciseResponse.of(
          exercise.getId(),
          exercise.getTitle(),
          exercise.getDescription(),
          exercise.getTopicId(),
          exercise.getLevelId(),
          exercise.getExerciseTypeId(),
          exercise.getTimeLimit(),
          exercise.getTotalQuestions(),
          exercise.getPassingScore(),
          exercise.getIsActive(),
          exercise.getCreatedAt(),
          exercise.getLastUpdatedAt(),
          exercise.getCreatedBy(),
          exercise.getLastUpdatedBy(),
          questionResponses,
          null,
          null
    );
  }

  @Override
  public void deleteExerciseManyToMany(Integer id) {
    log.info("===> Start deleteExerciseManyToMany");

    exerciseQuestionService.deleteAll(exerciseQuestionService.findAllByExerciseId(id));
    exerciseService.delete(id.longValue());


  }

  @Override
  public List<QuestionResponse> getAllQuestions() {
    log.info("Getting all questions in the system");
    List<Question> questions = questionService.findAll();
    
    return questions.stream()
          .map(question -> {
            // Get answers for each question
            List<Answer> answers = answerService.findByQuestionId(question.getId());
            List<AnswerResponse> answerResponses = answers.stream()
                  .map(answer -> AnswerResponse.of(
                        answer.getId(),
                        answer.getQuestionId(),
                        answer.getAnswerText(),
                        answer.getIsCorrect(),
                        answer.getExplanation(),
                        answer.getOrderIndex(),
                        answer.getCreatedAt()
                  ))
                  .collect(Collectors.toList());

            // Use questionService.toResponse() để handle words deserialization
            QuestionResponse questionResponse = questionService.toResponse(question);
            questionResponse.setAnswers(answerResponses);
            return questionResponse;
          })
          .collect(Collectors.toList());
  }

  private ExerciseResponse buildExerciseResponseWithRelationships(Exercise exercise, Integer exerciseId) {
    ExerciseResponse response = exerciseService.toResponse(exercise);
    
    // Get questions through many-to-many relationship - optimized with single query
    List<Integer> questionIds = exerciseQuestionService.findQuestionIdsByExerciseId(exerciseId);
    List<Question> questions = questionService.findByIds(questionIds);
    
    response.setQuestions(questions.stream()
          .map(questionService::toResponse)
          .collect(Collectors.toList()));

    return response;
  }
}
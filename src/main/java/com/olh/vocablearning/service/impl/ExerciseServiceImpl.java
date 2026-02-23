package com.olh.vocablearning.service.impl;

import com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest;
import com.olh.vocablearning.dto.request.exercise.ExerciseSubmitRequest;
import com.olh.vocablearning.dto.response.exercise.ExerciseGetResponse;
import com.olh.vocablearning.dto.response.exercise.ExerciseResultResponse;
import com.olh.vocablearning.dto.response.exercise.ExerciseResultResponse.UserAnswerResponse;
import com.olh.vocablearning.entity.exercise.*;
import com.olh.vocablearning.entity.exercise.ExerciseResult.CompletionStatus;
import com.olh.vocablearning.repository.*;
import com.olh.vocablearning.repository.custom.ExerciseCustomRepository;
import com.olh.vocablearning.dto.exercise.request.CreateExerciseRequest;
import com.olh.vocablearning.entity.exercise.Exercise;
import com.olh.vocablearning.exception.ExerciseNotFoundException;
import com.olh.vocablearning.repository.ExerciseRepository;
import com.olh.vocablearning.service.ExerciseService;
import jakarta.persistence.EntityNotFoundException;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import com.olh.vocablearning.dto.response.exercise.AnswerProgressResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExerciseServiceImpl implements ExerciseService {

    private final ExerciseCustomRepository exerciseCustomRepository;
    private final ExerciseRepository exerciseRepository;
    private final ExerciseResultRepository exerciseResultRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final ExerciseQuestionRepository exerciseQuestionRepository;

    @Override
    public Page<ExerciseGetResponse> getExercises(ExerciseFilterRequest filter, Pageable pageable) {
        return exerciseCustomRepository.findExercisesWithFilter(filter, pageable)
                .map(this::mapToExerciseResponse);
    }

    @Override
    public ExerciseGetResponse getExerciseById(Long exerciseId) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new EntityNotFoundException("Exercise not found with id: " + exerciseId));
        return mapToExerciseResponse(exercise);
    }

    @Override
    @Transactional
    public ExerciseResultResponse startExercise(Long exerciseId, Integer userId) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new EntityNotFoundException("Exercise not found with id: " + exerciseId));

        ExerciseResult result = new ExerciseResult();
        result.setExerciseId(exerciseId.intValue());
        result.setUserId(userId);
        result.setCompletionStatus(CompletionStatus.STARTED.toString());
        result.setCreatedAt(LocalDateTime.now().toEpochSecond(ZoneOffset.UTC));

        result = exerciseResultRepository.save(result);
        return mapToExerciseResultResponse(result);
    }

    @Override
    @Transactional
    public ExerciseResultResponse submitExercise(Integer resultId, ExerciseSubmitRequest request) {
        ExerciseResult result = exerciseResultRepository.findById(resultId)
                .orElseThrow(() -> new EntityNotFoundException("Exercise result not found with id: " + resultId));

        // Save user answers and calculate score
        int totalScore = 0;
        for (ExerciseSubmitRequest.UserAnswerRequest answerRequest : request.getAnswers()) {
            UserAnswer userAnswer = new UserAnswer();
            userAnswer.setId(answerRequest.getUserAnswerId());
            userAnswer.setExerciseResultId(resultId);
            userAnswer.setQuestionId(answerRequest.getQuestionId());
            userAnswer.setUserAnswer(answerRequest.getUserAnswer());
            userAnswer.setAnswerId(answerRequest.getAnswerId());

            // Get question to check type
            Question question = questionRepository.findById(answerRequest.getQuestionId())
                    .orElseThrow(() -> new EntityNotFoundException("Question not found"));

            boolean isCorrect = false;
            if ("MULTIPLE_CHOICE".equals(question.getQuestionType())) {
                // For multiple choice, check if selected answer is correct
                if (answerRequest.getAnswerId() != null) {
                    Answer selectedAnswer = answerRepository.findById(answerRequest.getAnswerId())
                            .orElseThrow(() -> new EntityNotFoundException("Answer not found"));
                    isCorrect = selectedAnswer.getIsCorrect();
                    userAnswer.setAnswerId(answerRequest.getAnswerId());
                }
            } else if ("FILL_IN_BLANK".equals(question.getQuestionType())) {
                // For fill in blank, get the correct answer from database
                List<Answer> answers = answerRepository.findByQuestionId(question.getId());
                if (!answers.isEmpty()) {
                    Answer correctAnswer = answers.get(0); // FILL_IN_BLANK chỉ có 1 đáp án
                    isCorrect = correctAnswer.getAnswerText().equalsIgnoreCase(answerRequest.getUserAnswer().trim());
                    userAnswer.setAnswerId(correctAnswer.getId());
                }
            }

            userAnswer.setIsCorrect(isCorrect);
            if (isCorrect) {
                totalScore++;
            }

            userAnswerRepository.save(userAnswer);
        }

        // Update exercise result
        result.setScore(totalScore);
        result.setCompletionStatus(CompletionStatus.COMPLETED.toString());
        exerciseResultRepository.save(result);

        return getExerciseResult(resultId);
    }

    @Override
    @Transactional
    public List<UserAnswerResponse> saveExercise(Integer resultId, ExerciseSubmitRequest request) {
        ExerciseResult result = exerciseResultRepository.findById(resultId)
            .orElseThrow(() -> new EntityNotFoundException("Exercise result not found with id: " + resultId));

        List<UserAnswer> userAnswers = new ArrayList<>();
        UserAnswer userAnswer;
        for (ExerciseSubmitRequest.UserAnswerRequest answerRequest : request.getAnswers()) {
            userAnswer = new UserAnswer();
              userAnswer.setExerciseResultId(resultId);
            userAnswer.setQuestionId(answerRequest.getQuestionId());
            userAnswer.setAnswerId(answerRequest.getAnswerId());
            userAnswer.setUserAnswer(answerRequest.getUserAnswer());
            userAnswers.add(userAnswer);
        }
        userAnswerRepository.saveAll(userAnswers);

        result.setCompletionStatus(CompletionStatus.ABANDONED.toString());

        return mapToUserAnswerResponses(userAnswers);
    }

    @Override
    public ExerciseResultResponse getExerciseResult(Integer resultId) {
        ExerciseResult result = exerciseResultRepository.findById(resultId)
                .orElseThrow(() -> new EntityNotFoundException("Exercise result not found with id: " + resultId));

        List<UserAnswer> userAnswers = userAnswerRepository.findByExerciseResultId(resultId);
        ExerciseResultResponse response = mapToExerciseResultResponse(result);
        response.setAnswers(mapToUserAnswerResponses(userAnswers));
        return response;
    }

    private ExerciseGetResponse mapToExerciseResponse(Exercise exercise) {
        ExerciseGetResponse response = new ExerciseGetResponse();
        response.setId(exercise.getId());
        response.setTitle(exercise.getTitle());
        response.setDescription(exercise.getDescription());
        response.setTopicId(exercise.getTopicId());
        response.setLevelId(exercise.getLevelId());
        response.setExerciseTypeId(exercise.getExerciseTypeId());
        response.setTimeLimit(exercise.getTimeLimit());
        response.setTotalQuestions(exercise.getTotalQuestions());
        response.setPassingScore(exercise.getPassingScore());
        response.setIsActive(exercise.getIsActive());

      List<Integer> questionIds = exerciseQuestionRepository.findQuestionIdsByExerciseId(Math.toIntExact(exercise.getId()));
      List<Question> questions = questionRepository.findByIds(questionIds);
      response.setQuestions(questions.stream()
          .map(this::mapToQuestionResponse)
          .collect(Collectors.toList()));

      return response;
    }

    private ExerciseGetResponse.QuestionResponse mapToQuestionResponse(Question question) {
        ExerciseGetResponse.QuestionResponse response = new ExerciseGetResponse.QuestionResponse();
        response.setId(question.getId());
        response.setQuestionText(question.getQuestionText());
        response.setQuestionType(question.getQuestionType().toString());

        List<Answer> answers = answerRepository.findByQuestionId(question.getId());
        response.setAnswers(answers.stream()
                .map(this::mapToAnswerResponse)
                .collect(Collectors.toList()));

        return response;
    }

    private ExerciseGetResponse.AnswerResponse mapToAnswerResponse(Answer answer) {
        ExerciseGetResponse.AnswerResponse response = new ExerciseGetResponse.AnswerResponse();
        response.setId(answer.getId());
        response.setAnswerText(answer.getAnswerText());
        response.setOrderIndex(answer.getOrderIndex());
        return response;
    }

    private ExerciseResultResponse mapToExerciseResultResponse(ExerciseResult result) {
        ExerciseResultResponse response = new ExerciseResultResponse();
        response.setResultId(result.getId());
        response.setExerciseId(result.getExerciseId());
        response.setUserId(result.getUserId());
        response.setScore(result.getScore());
        response.setDuration(result.getDuration());
        response.setCompletionStatus(result.getCompletionStatus().toString());
        return response;
    }

    private List<ExerciseResultResponse.UserAnswerResponse> mapToUserAnswerResponses(List<UserAnswer> userAnswers) {
        return userAnswers.stream()
                .map(this::mapToUserAnswerResponse)
                .collect(Collectors.toList());
    }

    private ExerciseResultResponse.UserAnswerResponse mapToUserAnswerResponse(UserAnswer userAnswer) {
        ExerciseResultResponse.UserAnswerResponse response = new ExerciseResultResponse.UserAnswerResponse();
        response.setQuestionId(userAnswer.getQuestionId());
        response.setAnswerId(userAnswer.getAnswerId());
        response.setUserAnswer(userAnswer.getUserAnswer());
        response.setIsCorrect(userAnswer.getIsCorrect());

        if (userAnswer.getAnswerId() != null) {
            Answer answer = answerRepository.findById(userAnswer.getAnswerId())
                    .orElse(null);
            if (answer != null) {
                response.setExplanation(answer.getExplanation());
            }
        }

        return response;
    }

  @Override
  public Exercise findById(Long id) {
    log.info("Find exercise by id: {}: ", id);

    return this.get(id);
  }

  @Override
  public Exercise save(Exercise exercise) {
    return exerciseRepository.save(exercise);
  }

  @Override
  public Exercise toEntity(CreateExerciseRequest request) {
    return Exercise.of(
        request.getTitle(),
        request.getDescription(),
        request.getTopicId(),
        request.getLevelId(),
        request.getExerciseTypeId(),
        request.getTimeLimit(),
        request.getTotalQuestions(),
        request.getPassingScore(),
        request.getIsActive()
    );
  }

  @Override
  public com.olh.vocablearning.dto.exercise.response.ExerciseResponse toResponse(Exercise exercise) {
    return com.olh.vocablearning.dto.exercise.response.ExerciseResponse.of(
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
        null,
        null,
        null
    );
  }

  @Override
  public Page<Exercise> findByFilters(Integer topicId, Integer levelId, Integer exerciseTypeId, String searchText, Pageable pageable) {
    return exerciseRepository.findByFilters(topicId, levelId, exerciseTypeId, null, searchText, pageable);
  }

  @Override
  public void delete(Long id) {
    Exercise exercise = this.get(id);
    exerciseRepository.delete(exercise);
  }

  @Override
  public Long count() {
    return exerciseRepository.count();
  }

  private Exercise get(Long id) {
    return exerciseRepository.findById(id).orElseThrow(() -> new ExerciseNotFoundException(id));
  }

  @Override
  public List<AnswerProgressResponse> getAnswerProgressByUser(Integer userId) {
    // B1: Lấy các bài đang làm dở group by exerciseId
    List<ExerciseResult> inProgressResults = exerciseResultRepository.findByUserIdAndCompletionStatus(
        userId, "ABANDONED");
    if (inProgressResults.isEmpty()) return List.of();
    List<ExerciseResult> distinctByExerciseId = inProgressResults.stream()
        .filter(distinctByKey(ExerciseResult::getExerciseId))
        .toList();


    // B2: Lấy tất cả exerciseResultId
    List<Integer> resultIds = distinctByExerciseId.stream().map(ExerciseResult::getId).toList();
    List<UserAnswer> allAnswers = userAnswerRepository.findByExerciseResultIdIn(resultIds);

    // B3: Map kết quả
    return distinctByExerciseId.stream().map(er -> {
        AnswerProgressResponse resp = new AnswerProgressResponse();
        resp.setExerciseId(er.getExerciseId());
        resp.setExerciseResultId(er.getId());
        List<AnswerProgressResponse.UserAnswerDTO> answerDTOs = allAnswers.stream()
            .filter(ans -> ans.getExerciseResultId().equals(er.getId()))
            .map(ans -> {
                AnswerProgressResponse.UserAnswerDTO dto = new AnswerProgressResponse.UserAnswerDTO();
                dto.setQuestionId(ans.getQuestionId());
                dto.setAnswerId(ans.getAnswerId());
                dto.setUserAnswer(ans.getUserAnswer());
                dto.setUserAnswerId(ans.getId());
                return dto;
            }).toList();
        resp.setAnswers(answerDTOs);
        return resp;
    }).toList();
  }

  public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
    Set<Object> seen = ConcurrentHashMap.newKeySet();
    return t -> seen.add(keyExtractor.apply(t));
  }
}
package com.olh.vocablearning.controller;

import com.olh.vocablearning.dto.common.GeneralResponse;
import com.olh.vocablearning.dto.request.progress.ActivityFilterRequest;
import com.olh.vocablearning.dto.request.progress.AccuracyFilterRequest;
import com.olh.vocablearning.dto.request.progress.ProgressLearningStatisticRequest;
import com.olh.vocablearning.dto.response.progress.ActivityResponse;
import com.olh.vocablearning.dto.response.progress.AccuracyResponse;
import com.olh.vocablearning.dto.response.progress.ProgressLearningStatisticResponse;
import com.olh.vocablearning.dto.response.progress.ProgressResponse;
import com.olh.vocablearning.facade.ProgressFacadeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.olh.vocablearning.constants.VocabularyConstants.SUCCESS;

@Slf4j
@RestController
@RequestMapping("/api/v1/progress")
@RequiredArgsConstructor
public class ProgressController {
  private final ProgressFacadeService progressFacadeService;

  @GetMapping("/vocabulary-learned")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<ProgressResponse> getProgress() {
    log.info("(getProgress) Getting learning progress");

    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.getProgress()
    );
  }

  @PostMapping("/activity")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<ActivityResponse> getActivityByMonth(
        @RequestBody ActivityFilterRequest request
  ) {
    log.info("(getActivityByMonth) month: {}, year: {}", request.getMonth(), request.getYear());

    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.getActivityByMonth(request)
    );
  }

  @PostMapping("/accuracy")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<AccuracyResponse> getAccuracyByTopic(@RequestBody AccuracyFilterRequest request) {
    log.info("(getAccuracyByTopic) topicId: {}", request.getTopicId());

    return GeneralResponse.ofSuccess(
        SUCCESS, progressFacadeService.getAccuracyByTopic(request)
    );
  }

  @PostMapping("/vocab/learning-statistic")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<ProgressLearningStatisticResponse> getLearningStatistic(@RequestBody ProgressLearningStatisticRequest request) {
    log.info("(getLearningStatistic) Getting learning statistic: {}", request);
    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.getLearningStatistic(request)
    );
  }

  @PostMapping("/deck/learning-statistic")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<ProgressLearningStatisticResponse> getDeckLearningStatistic(@RequestBody ProgressLearningStatisticRequest request) {
    log.info("(getDeckLearningStatistic) Getting deck learning statistic: {}", request);
    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.getDeckLearningStatistic(request)
    );
  }

  @GetMapping("/today/vocab-count")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Long> getTodayLearnedVocabularies() {
    log.info("(getTodayLearnedVocabularies) Getting today's learned vocabularies count");
    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.countTodayLearnedVocabularies()
    );
  }

  @GetMapping("/today/deck-count")
  @ResponseStatus(HttpStatus.OK)
  public GeneralResponse<Long> getTodayLearnedDecks() {
    log.info("(getTodayLearnedDecks) Getting today's learned decks count");
    return GeneralResponse.ofSuccess(
          SUCCESS, progressFacadeService.countTodayLearnedDecks()
    );
  }
}

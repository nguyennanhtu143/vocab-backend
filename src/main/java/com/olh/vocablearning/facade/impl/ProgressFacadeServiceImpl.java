package com.olh.vocablearning.facade.impl;

import com.olh.vocablearning.dto.request.progress.ProgressLearningStatisticRequest;
import com.olh.vocablearning.dto.response.progress.ProgressLearningStatisticResponse;
import com.olh.vocablearning.dto.request.progress.ActivityFilterRequest;
import com.olh.vocablearning.dto.response.progress.ActivityResponse;
import com.olh.vocablearning.dto.response.progress.ProgressResponse;
import com.olh.vocablearning.dto.request.progress.AccuracyFilterRequest;
import com.olh.vocablearning.dto.response.progress.AccuracyResponse;
import com.olh.vocablearning.facade.ProgressFacadeService;
import com.olh.vocablearning.service.ProgressService;
import com.olh.vocablearning.service.VocabularyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressFacadeServiceImpl implements ProgressFacadeService {
  private final ProgressService progressService;
  private final VocabularyService vocabularyService;

  @Override
  public ProgressResponse getProgress() {
    log.info("(getProgress) Getting learning progress");

    Long totalLearnedWords = progressService.countTotalLearnedWords();
    Long totalWords = vocabularyService.countActiveVocabularies();
    Long wordsLearnedToday = progressService.countWordsLearnedToday();
    Long completedDecks = progressService.countCompletedDecks();
    Long totalDecks = progressService.countTotalDecks();
    Long totalStudyTimeThisMonth = progressService.calculateTotalStudyTimeThisMonth();
    Long studyTimeToday = progressService.calculateStudyTimeToday();

    Double completedPercentage = totalDecks > 0
          ? (completedDecks.doubleValue() / totalDecks.doubleValue()) * 100
          : 0.0;

    log.info("(getProgress) Total learned words: {}, Total word: {}, Words learned today: {}, Completed decks: {}/{} ({}%), " +
                "Study time this month: {} minutes, Study time today: {} minutes",
          totalLearnedWords, totalWords, wordsLearnedToday, completedDecks, totalDecks, completedPercentage,
          totalStudyTimeThisMonth, studyTimeToday);

    return ProgressResponse.builder()
          .totalLearnedWords(totalLearnedWords)
          .totalWords(totalWords)
          .wordsLearnedToday(wordsLearnedToday)
          .totalCompletedDecks(completedDecks)
          .completedDecksPercentage(completedPercentage)
          .totalStudyTimeThisMonth(totalStudyTimeThisMonth)
          .studyTimeToday(studyTimeToday)
          .build();
  }

  @Override
  public ActivityResponse getActivityByMonth(ActivityFilterRequest request) {
    log.info("(getActivityByMonth) month: {}, year: {}", request.getMonth(), request.getYear());

    return progressService.getActivityByMonth(request);
  }

  @Override
  public AccuracyResponse getAccuracyByTopic(AccuracyFilterRequest request) {
    log.info("(getAccuracyByTopic) topicId: {}", request.getTopicId());

    return progressService.getAccuracyByTopic(request);
  }

  @Override
  public ProgressLearningStatisticResponse getLearningStatistic(ProgressLearningStatisticRequest request) {
    log.info("(getLearningStatistic) Getting learning statistic: {}", request);
    return progressService.getLearningStatistic(request);
  }

  @Override
  public ProgressLearningStatisticResponse getDeckLearningStatistic(ProgressLearningStatisticRequest request) {
    log.info("(getDeckLearningStatistic) Getting deck learning statistic: {}", request);
    return progressService.getDeckLearningStatistic(request);
  }

  @Override
  public Long countTodayLearnedVocabularies() {
    log.info("(countTodayLearnedVocabularies) Counting today's learned vocabularies");
    return progressService.countTodayLearnedVocabularies();
  }

  @Override
  public Long countTodayLearnedDecks() {
    log.info("(countTodayLearnedDecks) Counting today's learned decks");
    return progressService.countTodayLearnedDecks();
  }
}

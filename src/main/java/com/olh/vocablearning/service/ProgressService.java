package com.olh.vocablearning.service;

import com.olh.vocablearning.dto.request.progress.ActivityFilterRequest;
import com.olh.vocablearning.dto.response.progress.ActivityResponse;
import com.olh.vocablearning.dto.request.progress.AccuracyFilterRequest;
import com.olh.vocablearning.dto.response.progress.AccuracyResponse;

import com.olh.vocablearning.dto.request.progress.ProgressLearningStatisticRequest;
import com.olh.vocablearning.dto.response.progress.ProgressLearningStatisticResponse;

public interface ProgressService {
  Long countTotalLearnedWords();

  Long countWordsLearnedToday();

  Long countCompletedDecks();

  Long countTotalDecks();

  Long calculateTotalStudyTimeThisMonth();

  Long calculateStudyTimeToday();

  ActivityResponse getActivityByMonth(ActivityFilterRequest request);

  AccuracyResponse getAccuracyByTopic(AccuracyFilterRequest request);

  ProgressLearningStatisticResponse getLearningStatistic(ProgressLearningStatisticRequest request);

  ProgressLearningStatisticResponse getDeckLearningStatistic(ProgressLearningStatisticRequest request);

  Long countTodayLearnedVocabularies();

  Long countTodayLearnedDecks();
}

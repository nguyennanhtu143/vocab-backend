package com.olh.vocablearning.facade;

import com.olh.vocablearning.dto.request.progress.ActivityFilterRequest;
import com.olh.vocablearning.dto.request.progress.ProgressLearningStatisticRequest;
import com.olh.vocablearning.dto.response.progress.ActivityResponse;
import com.olh.vocablearning.dto.response.progress.ProgressLearningStatisticResponse;
import com.olh.vocablearning.dto.response.progress.ProgressResponse;
import com.olh.vocablearning.dto.request.progress.AccuracyFilterRequest;
import com.olh.vocablearning.dto.response.progress.AccuracyResponse;

public interface ProgressFacadeService {
  ProgressResponse getProgress();

  ProgressLearningStatisticResponse getLearningStatistic(ProgressLearningStatisticRequest request);

  ProgressLearningStatisticResponse getDeckLearningStatistic(ProgressLearningStatisticRequest request);

  ActivityResponse getActivityByMonth(ActivityFilterRequest request);

  AccuracyResponse getAccuracyByTopic(AccuracyFilterRequest request);

  Long countTodayLearnedVocabularies();

  Long countTodayLearnedDecks();
}

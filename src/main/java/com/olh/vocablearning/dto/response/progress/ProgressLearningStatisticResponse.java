package com.olh.vocablearning.dto.response.progress;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ProgressLearningStatisticResponse {
    private List<ProgressLearningStatisticItem> statistics;

    public ProgressLearningStatisticResponse() {}

    public ProgressLearningStatisticResponse(List<ProgressLearningStatisticItem> statistics) {
        this.statistics = statistics;
    }

}
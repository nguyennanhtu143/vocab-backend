package com.olh.vocablearning.dto.response.progress;

public class ProgressLearningStatisticItem {
    private String label;
    private Long value;

    public ProgressLearningStatisticItem() {}

    public ProgressLearningStatisticItem(String label, Long value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Long getValue() {
        return value;
    }

    public void setValue(Long value) {
        this.value = value;
    }
} 
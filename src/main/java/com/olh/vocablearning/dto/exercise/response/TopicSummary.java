package com.olh.vocablearning.dto.exercise.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicSummary {
    private Integer id;
    private String name;
    private Integer vocabularyCount; // số từ vựng được sử dụng từ topic này
} 
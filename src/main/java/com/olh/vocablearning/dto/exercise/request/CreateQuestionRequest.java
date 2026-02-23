package com.olh.vocablearning.dto.exercise.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateQuestionRequest {
    private String questionText;
    private String questionType;
    private String difficulty;
    private String explanation;
    private Integer orderIndex;
    private String imageUrl;
    private String audioUrl;
    private List<String> words; // Danh sách từ cho word_ordering questions
    private List<CreateAnswerRequest> answers;
} 
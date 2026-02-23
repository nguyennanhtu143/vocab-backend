package com.olh.vocablearning.dto.exercise.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.constants.DifficultEnum;
import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateQuestionRequest {
    private Integer id;
    private String questionText;
    private String questionType;
    private String explanation;
    private DifficultEnum difficulty;
    private Integer orderIndex;
    private List<UpdateAnswerRequest> answers;
    private Boolean removeImage;
    private Boolean removeAudio;
} 
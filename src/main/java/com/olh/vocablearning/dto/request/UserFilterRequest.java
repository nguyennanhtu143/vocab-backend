package com.olh.vocablearning.dto.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.dto.common.TimeDTO;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserFilterRequest {
    private String keyword;
    private TimeDTO time;
    private Integer page;
    private Integer size;
} 
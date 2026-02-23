package com.olh.vocablearning.dto.request.progress;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProgressLearningStatisticRequest {
    private String type; // "week", "month", "year"
    private Integer year;  // Năm muốn thống kê
    private Integer month; // Tháng muốn thống kê
    private Integer week;  // Tuần muốn thống kê

    public ProgressLearningStatisticRequest() {}

}
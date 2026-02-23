package com.olh.vocablearning.dto.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.olh.vocablearning.entity.SystemLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class SystemLogResponse {
    private Long id;
    private String action;
    private String actionType;
    private String details;
    private String ipAddress;
    private Long createdAt;
    private Long createdBy;
    private Long lastUpdatedAt;
    private Long lastUpdatedBy;

    public static SystemLogResponse from(SystemLog systemLog) {
        return SystemLogResponse.builder()
                .id(systemLog.getId())
                .action(systemLog.getAction())
                .actionType(systemLog.getActionType())
                .details(systemLog.getDetails())
                .ipAddress(systemLog.getIpAddress())
                .createdAt(systemLog.getCreatedAt())
                .createdBy(systemLog.getCreatedBy())
                .lastUpdatedAt(systemLog.getLastUpdatedAt())
                .lastUpdatedBy(systemLog.getLastUpdatedBy())
                .build();
    }
} 
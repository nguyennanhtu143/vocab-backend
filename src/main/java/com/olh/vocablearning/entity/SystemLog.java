package com.olh.vocablearning.entity;

import com.olh.vocablearning.entity.base.BaseEntityWithUpdater;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "system_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SystemLog extends BaseEntityWithUpdater<Long> {
    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "details", columnDefinition = "text")
    private String details;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;
} 
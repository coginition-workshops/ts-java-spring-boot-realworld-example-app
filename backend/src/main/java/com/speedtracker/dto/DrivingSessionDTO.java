package com.speedtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrivingSessionDTO {
    private Long id;
    private Long userId;
    private String username;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double averageSpeed;
    private Double maxSpeed;
    private Double totalDistance;
    private boolean active;
}

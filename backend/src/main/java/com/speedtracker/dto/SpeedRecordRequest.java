package com.speedtracker.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeedRecordRequest {
    @NotNull(message = "Session ID is required")
    private Long sessionId;

    @NotNull(message = "Speed is required")
    private Double speed;

    private Double latitude;
    private Double longitude;
}

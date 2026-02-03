package com.speedtracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeedRecordDTO {
    private Long id;
    private Long sessionId;
    private Double speed;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;
}

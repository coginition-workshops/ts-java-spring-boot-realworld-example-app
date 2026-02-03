package com.speedtracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "driving_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrivingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Double averageSpeed;

    private Double maxSpeed;

    private Double totalDistance;

    private boolean active;

    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
        active = true;
        averageSpeed = 0.0;
        maxSpeed = 0.0;
        totalDistance = 0.0;
    }
}

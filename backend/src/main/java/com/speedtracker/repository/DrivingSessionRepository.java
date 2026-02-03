package com.speedtracker.repository;

import com.speedtracker.entity.DrivingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DrivingSessionRepository extends JpaRepository<DrivingSession, Long> {
    List<DrivingSession> findByUserIdOrderByStartTimeDesc(Long userId);
    Optional<DrivingSession> findByUserIdAndActiveTrue(Long userId);
    List<DrivingSession> findByUserIdAndActiveFalseOrderByStartTimeDesc(Long userId);
}

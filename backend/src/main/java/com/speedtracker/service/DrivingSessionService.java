package com.speedtracker.service;

import com.speedtracker.dto.DrivingSessionDTO;
import com.speedtracker.entity.DrivingSession;
import com.speedtracker.entity.User;
import com.speedtracker.repository.DrivingSessionRepository;
import com.speedtracker.repository.SpeedRecordRepository;
import com.speedtracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DrivingSessionService {

    @Autowired
    private DrivingSessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpeedRecordRepository speedRecordRepository;

    public DrivingSessionDTO startSession(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if user already has an active session
        if (sessionRepository.findByUserIdAndActiveTrue(userId).isPresent()) {
            throw new RuntimeException("User already has an active driving session");
        }

        DrivingSession session = new DrivingSession();
        session.setUser(user);
        
        DrivingSession savedSession = sessionRepository.save(session);
        return convertToDTO(savedSession);
    }

    public DrivingSessionDTO endSession(Long sessionId) {
        DrivingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (!session.isActive()) {
            throw new RuntimeException("Session is already ended");
        }

        // Calculate final statistics
        Double avgSpeed = speedRecordRepository.findAverageSpeedBySessionId(sessionId);
        Double maxSpeed = speedRecordRepository.findMaxSpeedBySessionId(sessionId);

        session.setEndTime(LocalDateTime.now());
        session.setActive(false);
        session.setAverageSpeed(avgSpeed != null ? avgSpeed : 0.0);
        session.setMaxSpeed(maxSpeed != null ? maxSpeed : 0.0);

        DrivingSession savedSession = sessionRepository.save(session);
        return convertToDTO(savedSession);
    }

    public DrivingSessionDTO getSessionById(Long sessionId) {
        DrivingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        return convertToDTO(session);
    }

    public List<DrivingSessionDTO> getUserSessions(Long userId) {
        return sessionRepository.findByUserIdOrderByStartTimeDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DrivingSessionDTO getActiveSession(Long userId) {
        DrivingSession session = sessionRepository.findByUserIdAndActiveTrue(userId)
                .orElse(null);
        return session != null ? convertToDTO(session) : null;
    }

    public List<DrivingSessionDTO> getCompletedSessions(Long userId) {
        return sessionRepository.findByUserIdAndActiveFalseOrderByStartTimeDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private DrivingSessionDTO convertToDTO(DrivingSession session) {
        return new DrivingSessionDTO(
                session.getId(),
                session.getUser().getId(),
                session.getUser().getUsername(),
                session.getStartTime(),
                session.getEndTime(),
                session.getAverageSpeed(),
                session.getMaxSpeed(),
                session.getTotalDistance(),
                session.isActive()
        );
    }
}

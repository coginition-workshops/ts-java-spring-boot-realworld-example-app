package com.speedtracker.service;

import com.speedtracker.dto.SpeedRecordDTO;
import com.speedtracker.dto.SpeedRecordRequest;
import com.speedtracker.entity.DrivingSession;
import com.speedtracker.entity.SpeedRecord;
import com.speedtracker.repository.DrivingSessionRepository;
import com.speedtracker.repository.SpeedRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SpeedRecordService {

    @Autowired
    private SpeedRecordRepository speedRecordRepository;

    @Autowired
    private DrivingSessionRepository sessionRepository;

    public SpeedRecordDTO recordSpeed(SpeedRecordRequest request) {
        DrivingSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (!session.isActive()) {
            throw new RuntimeException("Cannot record speed for an ended session");
        }

        SpeedRecord record = new SpeedRecord();
        record.setSession(session);
        record.setSpeed(request.getSpeed());
        record.setLatitude(request.getLatitude());
        record.setLongitude(request.getLongitude());

        SpeedRecord savedRecord = speedRecordRepository.save(record);

        // Update session max speed if needed
        if (request.getSpeed() > session.getMaxSpeed()) {
            session.setMaxSpeed(request.getSpeed());
            sessionRepository.save(session);
        }

        return convertToDTO(savedRecord);
    }

    public List<SpeedRecordDTO> getSessionRecords(Long sessionId) {
        return speedRecordRepository.findBySessionIdOrderByTimestampDesc(sessionId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Double getAverageSpeed(Long sessionId) {
        return speedRecordRepository.findAverageSpeedBySessionId(sessionId);
    }

    public Double getMaxSpeed(Long sessionId) {
        return speedRecordRepository.findMaxSpeedBySessionId(sessionId);
    }

    private SpeedRecordDTO convertToDTO(SpeedRecord record) {
        return new SpeedRecordDTO(
                record.getId(),
                record.getSession().getId(),
                record.getSpeed(),
                record.getLatitude(),
                record.getLongitude(),
                record.getTimestamp()
        );
    }
}

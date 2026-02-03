package com.speedtracker.controller;

import com.speedtracker.dto.SpeedRecordDTO;
import com.speedtracker.dto.SpeedRecordRequest;
import com.speedtracker.service.SpeedRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/speed-records")
@CrossOrigin(origins = "*")
public class SpeedRecordController {

    @Autowired
    private SpeedRecordService speedRecordService;

    @PostMapping
    public ResponseEntity<SpeedRecordDTO> recordSpeed(@Valid @RequestBody SpeedRecordRequest request) {
        return ResponseEntity.ok(speedRecordService.recordSpeed(request));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<SpeedRecordDTO>> getSessionRecords(@PathVariable Long sessionId) {
        return ResponseEntity.ok(speedRecordService.getSessionRecords(sessionId));
    }

    @GetMapping("/session/{sessionId}/average")
    public ResponseEntity<Double> getAverageSpeed(@PathVariable Long sessionId) {
        Double avgSpeed = speedRecordService.getAverageSpeed(sessionId);
        return ResponseEntity.ok(avgSpeed != null ? avgSpeed : 0.0);
    }

    @GetMapping("/session/{sessionId}/max")
    public ResponseEntity<Double> getMaxSpeed(@PathVariable Long sessionId) {
        Double maxSpeed = speedRecordService.getMaxSpeed(sessionId);
        return ResponseEntity.ok(maxSpeed != null ? maxSpeed : 0.0);
    }
}

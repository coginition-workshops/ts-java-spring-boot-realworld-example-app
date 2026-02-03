package com.speedtracker.controller;

import com.speedtracker.dto.DrivingSessionDTO;
import com.speedtracker.service.DrivingSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class DrivingSessionController {

    @Autowired
    private DrivingSessionService sessionService;

    @PostMapping("/start/{userId}")
    public ResponseEntity<DrivingSessionDTO> startSession(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionService.startSession(userId));
    }

    @PostMapping("/end/{sessionId}")
    public ResponseEntity<DrivingSessionDTO> endSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(sessionService.endSession(sessionId));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<DrivingSessionDTO> getSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(sessionService.getSessionById(sessionId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DrivingSessionDTO>> getUserSessions(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionService.getUserSessions(userId));
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<DrivingSessionDTO> getActiveSession(@PathVariable Long userId) {
        DrivingSessionDTO session = sessionService.getActiveSession(userId);
        if (session == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(session);
    }

    @GetMapping("/user/{userId}/completed")
    public ResponseEntity<List<DrivingSessionDTO>> getCompletedSessions(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionService.getCompletedSessions(userId));
    }
}

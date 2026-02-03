package com.speedtracker.repository;

import com.speedtracker.entity.SpeedRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpeedRecordRepository extends JpaRepository<SpeedRecord, Long> {
    List<SpeedRecord> findBySessionIdOrderByTimestampDesc(Long sessionId);
    
    @Query("SELECT AVG(sr.speed) FROM SpeedRecord sr WHERE sr.session.id = :sessionId")
    Double findAverageSpeedBySessionId(Long sessionId);
    
    @Query("SELECT MAX(sr.speed) FROM SpeedRecord sr WHERE sr.session.id = :sessionId")
    Double findMaxSpeedBySessionId(Long sessionId);
    
    @Query("SELECT COUNT(sr) FROM SpeedRecord sr WHERE sr.session.id = :sessionId")
    Long countBySessionId(Long sessionId);
}

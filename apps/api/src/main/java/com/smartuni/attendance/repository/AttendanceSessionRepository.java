package com.smartuni.attendance.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.attendance.domain.AttendanceSession;

@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findByScheduleInstanceId(Long scheduleInstanceId);
    Optional<AttendanceSession> findByAttendanceCodeAndIsActiveTrue(String code);
}

package com.smartuni.exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartuni.exam.domain.ExamScheduleRoom;

public interface ExamScheduleRoomRepository extends JpaRepository<ExamScheduleRoom, Long> {
    List<ExamScheduleRoom> findByExamScheduleId(Long examScheduleId);
}

package com.smartuni.exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartuni.exam.domain.ExamSlot;

public interface ExamSlotRepository extends JpaRepository<ExamSlot, Long> {
    List<ExamSlot> findByExamScheduleId(Long scheduleId);
    void deleteByExamScheduleId(Long scheduleId);
}

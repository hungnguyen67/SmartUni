package com.smartuni.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartuni.exam.domain.ExamSlotRoom;

public interface ExamSlotRoomRepository extends JpaRepository<ExamSlotRoom, Long> {
}

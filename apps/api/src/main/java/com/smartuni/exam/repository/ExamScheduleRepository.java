package com.smartuni.exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.exam.domain.ExamSchedule;

@Repository
public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    List<ExamSchedule> findByCourseClassId(Long courseClassId);
    List<ExamSchedule> findByProctorUserId(Long proctorId);
    List<ExamSchedule> findByCourseClassLecturerUserId(Long lecturerId);
    List<ExamSchedule> findByRoomsProctorUserId(Long lecturerId);
}

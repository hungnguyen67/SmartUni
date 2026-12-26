package com.smartuni.course.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.course.domain.ClassSchedulePattern;

@Repository
public interface ClassSchedulePatternRepository extends JpaRepository<ClassSchedulePattern, Long> {
    List<ClassSchedulePattern> findByCourseClassId(Long courseClassId);
}

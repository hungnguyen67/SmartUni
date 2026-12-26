package com.smartuni.course.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.course.domain.CourseRegistration;

@Repository
public interface CourseRegistrationRepository extends JpaRepository<CourseRegistration, Long> {
    List<CourseRegistration> findByStudentUserId(Long studentId);
    List<CourseRegistration> findByCourseClassId(Long courseClassId);
    List<CourseRegistration> findByCourseClassIdIn(java.util.Collection<Long> courseClassIds);
    Optional<CourseRegistration> findByCourseClassIdAndStudentUserId(Long courseClassId, Long studentId);
    List<CourseRegistration> findByStudentUserIdAndCourseClassSemesterId(Long studentId, Long semesterId);
}

package com.smartuni.academic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.Curriculum;

@Repository
public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
    List<Curriculum> findByMajorId(Long majorId);
    Optional<Curriculum> findByCurriculumName(String curriculumName);
}

package com.smartuni.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.CurriculumSubject;
import com.smartuni.academic.domain.CurriculumSubjectKey;

@Repository
public interface CurriculumSubjectRepository extends JpaRepository<CurriculumSubject, CurriculumSubjectKey> {
    List<CurriculumSubject> findByCurriculumId(Long curriculumId);
    long countByCurriculumId(Long curriculumId);

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByCurriculumId(Long curriculumId);
}

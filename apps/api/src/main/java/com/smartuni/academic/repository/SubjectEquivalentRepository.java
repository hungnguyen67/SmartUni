package com.smartuni.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.SubjectEquivalent;
import com.smartuni.academic.domain.SubjectEquivalentKey;

@Repository
public interface SubjectEquivalentRepository extends JpaRepository<SubjectEquivalent, SubjectEquivalentKey> {
    List<SubjectEquivalent> findBySubjectIdIn(List<Long> subjectIds);

    List<SubjectEquivalent> findBySubjectId(Long subjectId);

    void deleteBySubjectId(Long subjectId);
}

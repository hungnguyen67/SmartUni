package com.smartuni.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.SubjectPrerequisite;
import com.smartuni.academic.domain.SubjectPrerequisiteKey;

@Repository
public interface SubjectPrerequisiteRepository extends JpaRepository<SubjectPrerequisite, SubjectPrerequisiteKey> {
    List<SubjectPrerequisite> findBySubjectIdIn(List<Long> subjectIds);

    List<SubjectPrerequisite> findBySubjectId(Long subjectId);

    void deleteBySubjectId(Long subjectId);
}

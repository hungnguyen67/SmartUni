package com.smartuni.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.KnowledgeBlock;

@Repository
public interface KnowledgeBlockRepository extends JpaRepository<KnowledgeBlock, Long> {
    List<KnowledgeBlock> findByCurriculumId(Long curriculumId);

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByCurriculumId(Long curriculumId);
}

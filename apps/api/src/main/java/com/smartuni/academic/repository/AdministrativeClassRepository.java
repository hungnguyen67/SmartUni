package com.smartuni.academic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartuni.academic.domain.AdministrativeClass;

@Repository
public interface AdministrativeClassRepository extends JpaRepository<AdministrativeClass, Long> {
    List<AdministrativeClass> findByAdvisorUserId(Long userId);
    Optional<AdministrativeClass> findByClassName(String className);
    Optional<AdministrativeClass> findByClassCode(String classCode);
}

package com.smartuni.academic.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartuni.academic.domain.Curriculum;
import com.smartuni.academic.domain.CurriculumSubject;
import com.smartuni.academic.domain.KnowledgeBlock;
import com.smartuni.academic.domain.Major;
import com.smartuni.academic.dto.MajorDTO;
import com.smartuni.academic.repository.CurriculumRepository;
import com.smartuni.academic.repository.CurriculumSubjectRepository;
import com.smartuni.academic.repository.FacultyRepository;
import com.smartuni.academic.repository.KnowledgeBlockRepository;
import com.smartuni.academic.repository.MajorRepository;

@Service
public class MajorService {

    @Autowired
    private MajorRepository majorRepository;

    @Autowired
    private CurriculumRepository curriculumRepository;

    @Autowired
    private com.smartuni.academic.repository.CurriculumSubjectRepository curriculumSubjectRepository;

    @Autowired
    private com.smartuni.academic.repository.KnowledgeBlockRepository knowledgeBlockRepository;

    @Autowired
    private com.smartuni.academic.repository.FacultyRepository facultyRepository;

    public List<MajorDTO> getAllMajors() {
        return majorRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public MajorDTO getMajorById(Long id) {
        Major major = majorRepository.findById(id).orElseThrow(() -> new RuntimeException("Major not found"));
        return convertToDTO(major);
    }

    public MajorDTO createMajor(MajorDTO majorDTO) {
        Major major = new Major();
        major.setMajorCode(majorDTO.getMajorCode());
        major.setMajorName(majorDTO.getMajorName());
        if (majorDTO.getFacultyId() != null) {
            major.setFaculty(facultyRepository.findById(majorDTO.getFacultyId()).orElse(null));
        }
        major.setDescription(majorDTO.getDescription());
        major.setStatus(majorDTO.getStatus() != null ? com.smartuni.academic.domain.Major.Status.valueOf(majorDTO.getStatus())
                : com.smartuni.academic.domain.Major.Status.ACTIVE);
        Major savedMajor = majorRepository.save(major);
        return convertToDTO(savedMajor);
    }

    public MajorDTO updateMajor(Long id, MajorDTO majorDTO) {
        Major major = majorRepository.findById(id).orElseThrow(() -> new RuntimeException("Major not found"));
        major.setMajorCode(majorDTO.getMajorCode());
        major.setMajorName(majorDTO.getMajorName());
        if (majorDTO.getFacultyId() != null) {
            major.setFaculty(facultyRepository.findById(majorDTO.getFacultyId()).orElse(null));
        }
        major.setDescription(majorDTO.getDescription());
        if (majorDTO.getStatus() != null) {
            major.setStatus(com.smartuni.academic.domain.Major.Status.valueOf(majorDTO.getStatus()));
        }
        Major savedMajor = majorRepository.save(major);
        return convertToDTO(savedMajor);
    }

    public void deleteMajor(Long id) {
        majorRepository.deleteById(id);
    }

    private MajorDTO convertToDTO(Major major) {
        List<Curriculum> curriculums = curriculumRepository.findByMajorId(major.getId());
        int numberOfCurriculums = curriculums.size();

        int totalCredits = 0;
        String activeCurriculumName = "-";
        int totalSubjects = 0;
        int totalKnowledgeBlocks = 0;

        if (!curriculums.isEmpty()) {
            curriculums.sort((c1, c2) -> c2.getAppliedYear().compareTo(c1.getAppliedYear()));
            activeCurriculumName = curriculums.get(0).getCurriculumName();

            java.util.Set<Long> uniqueSubjectIds = new java.util.HashSet<>();
            java.util.Set<String> uniqueBlockNames = new java.util.HashSet<>();

            for (Curriculum curriculum : curriculums) {
                List<com.smartuni.academic.domain.CurriculumSubject> curriculumSubjects = curriculumSubjectRepository
                        .findByCurriculumId(curriculum.getId());
                for (com.smartuni.academic.domain.CurriculumSubject cs : curriculumSubjects) {
                    if (cs.getSubject() != null && !uniqueSubjectIds.contains(cs.getSubject().getId())) {
                        uniqueSubjectIds.add(cs.getSubject().getId());
                        totalCredits += cs.getSubject().getCredits();
                    }
                }
                List<com.smartuni.academic.domain.KnowledgeBlock> blocks = knowledgeBlockRepository
                        .findByCurriculumId(curriculum.getId());
                if (blocks != null) {
                    for (com.smartuni.academic.domain.KnowledgeBlock b : blocks) {
                        uniqueBlockNames.add(b.getBlockName());
                    }
                }
            }
            totalSubjects = uniqueSubjectIds.size();
            totalKnowledgeBlocks = uniqueBlockNames.size();
        }

        MajorDTO dto = new MajorDTO(
                major.getId(),
                major.getMajorCode(),
                major.getMajorName(),
                major.getFaculty() != null ? major.getFaculty().getId() : null,
                major.getFaculty() != null ? major.getFaculty().getFacultyName() : "-",
                major.getFaculty() != null ? major.getFaculty().getFacultyCode() : "-",
                major.getDescription(),
                numberOfCurriculums,
                totalCredits,
                major.getStatus().name(),
                activeCurriculumName,
                totalSubjects,
                totalKnowledgeBlocks);
        dto.setCreatedAt(major.getCreatedAt());
        dto.setUpdatedAt(major.getUpdatedAt());
        return dto;
    }
}

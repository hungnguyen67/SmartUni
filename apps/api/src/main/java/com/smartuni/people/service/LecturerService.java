package com.smartuni.people.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartuni.academic.domain.AdministrativeClass;
import com.smartuni.academic.domain.Faculty;
import com.smartuni.academic.repository.AdministrativeClassRepository;
import com.smartuni.academic.repository.FacultyRepository;
import com.smartuni.common.exception.ApiException;
import com.smartuni.course.domain.CourseClass;
import com.smartuni.course.repository.CourseClassRepository;
import com.smartuni.identity.domain.Role;
import com.smartuni.identity.domain.User;
import com.smartuni.identity.repository.RoleRepository;
import com.smartuni.identity.repository.UserRepository;
import com.smartuni.people.domain.LecturerProfile;
import com.smartuni.people.dto.LecturerDTO;
import com.smartuni.people.repository.LecturerProfileRepository;

@Service
public class LecturerService {

    @Autowired
    private LecturerProfileRepository lecturerProfileRepository;

    @Autowired
    private AdministrativeClassRepository administrativeClassRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseClassRepository courseClassRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<LecturerDTO> getAllLecturers(String searchTerm, Long facultyId) {
        List<LecturerProfile> lecturers = lecturerProfileRepository.searchLecturers(searchTerm, facultyId);
        return lecturers.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional
    public LecturerDTO createLecturer(LecturerDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ApiException("Email '" + dto.getEmail() + "' đã tồn tại trong hệ thống!", HttpStatus.CONFLICT);
        }

        if (dto.getLecturerCode() != null && lecturerProfileRepository.existsByLecturerCode(dto.getLecturerCode())) {
            throw new ApiException("Mã giảng viên '" + dto.getLecturerCode() + "' đã tồn tại!", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setAccountStatus(User.AccountStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        Role lecturerRole = roleRepository.findByName("LECTURER")
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vai trò LECTURER"));
        user.setRole(lecturerRole);

        updateUserFields(user, dto);
        userRepository.save(user);

        LecturerProfile profile = new LecturerProfile();
        profile.setUser(user);
        updateProfileFields(profile, dto);
        profile.setCreatedAt(LocalDateTime.now());

        lecturerProfileRepository.save(profile);
        return convertToDTO(profile);
    }

    @Transactional
    public LecturerDTO updateLecturer(Long id, LecturerDTO dto) {
        LecturerProfile profile = lecturerProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giảng viên"));

        User user = profile.getUser();
        updateUserFields(user, dto);
        userRepository.save(user);

        updateProfileFields(profile, dto);
        lecturerProfileRepository.save(profile);

        return convertToDTO(profile);
    }

    @Transactional
    public void deleteLecturer(Long id) {
        LecturerProfile profile = lecturerProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giảng viên"));
        User user = profile.getUser();

        // Clear advisor from administrative classes
        List<AdministrativeClass> adminClasses = administrativeClassRepository.findByAdvisorUserId(id);
        for (AdministrativeClass ac : adminClasses) {
            ac.setAdvisor(null);
            administrativeClassRepository.save(ac);
        }

        // Clear lecturer from course classes
        List<CourseClass> courseClasses = courseClassRepository.findByLecturerUserId(id);
        for (CourseClass cc : courseClasses) {
            cc.setLecturer(null);
            courseClassRepository.save(cc);
        }

        lecturerProfileRepository.delete(profile);
        userRepository.delete(user);
    }

    private void updateUserFields(User user, LecturerDTO dto) {
        user.setLastName(dto.getLastName() != null ? dto.getLastName() : "");
        user.setFirstName(dto.getFirstName() != null ? dto.getFirstName() : "");
        user.setPhone(dto.getPhone());
        user.setBirthday(dto.getBirthday());
        user.setAddress(dto.getAddress());
        user.setAvatar(dto.getAvatar());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getIsEmailVerified() != null) {
            user.setIsEmailVerified(dto.getIsEmailVerified());
        }
        if (dto.getGender() != null) {
            user.setGender(User.Gender.valueOf(dto.getGender()));
        }
        user.setUpdatedAt(LocalDateTime.now());
    }

    private void updateProfileFields(LecturerProfile profile, LecturerDTO dto) {
        profile.setLecturerCode(dto.getLecturerCode());
        profile.setSpecialization(dto.getSpecialization());
        profile.setDegree(dto.getDegree());
        profile.setAcademicRank(dto.getAcademicRank());

        if (dto.getFacultyId() != null) {
            Faculty faculty = facultyRepository.findById(dto.getFacultyId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khoa"));
            profile.setFaculty(faculty);
        }

        if (dto.getStatus() != null) {
            profile.setStatus(LecturerProfile.Status.valueOf(dto.getStatus()));
        }
        profile.setUpdatedAt(LocalDateTime.now());
    }

    private LecturerDTO convertToDTO(LecturerProfile lecturer) {
        LecturerDTO dto = new LecturerDTO();
        dto.setId(lecturer.getUserId());
        dto.setLecturerCode(lecturer.getLecturerCode());
        dto.setLastName(lecturer.getUser().getLastName());
        dto.setFirstName(lecturer.getUser().getFirstName());
        dto.setEmail(lecturer.getUser().getEmail());
        dto.setFacultyId(lecturer.getFaculty() != null ? lecturer.getFaculty().getId() : null);
        dto.setFacultyName(lecturer.getFaculty() != null ? lecturer.getFaculty().getFacultyName() : null);
        dto.setSpecialization(lecturer.getSpecialization());
        dto.setDegree(lecturer.getDegree());
        dto.setAcademicRank(lecturer.getAcademicRank());
        dto.setPhone(lecturer.getUser().getPhone());
        dto.setBirthday(lecturer.getUser().getBirthday());
        dto.setAddress(lecturer.getUser().getAddress());
        dto.setGender(lecturer.getUser().getGender() != null ? lecturer.getUser().getGender().name() : null);
        dto.setStatus(lecturer.getStatus() != null ? lecturer.getStatus().name() : null);
        dto.setCreatedAt(lecturer.getCreatedAt());
        dto.setUpdatedAt(lecturer.getUpdatedAt());

        List<AdministrativeClass> classes = administrativeClassRepository.findByAdvisorUserId(lecturer.getUserId());
        dto.setAdvisorClasses(classes.stream()
                .map(AdministrativeClass::getClassCode)
                .collect(Collectors.toList()));

        return dto;
    }
}

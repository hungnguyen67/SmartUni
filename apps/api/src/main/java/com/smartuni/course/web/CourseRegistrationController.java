package com.smartuni.course.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartuni.course.dto.CourseRegistrationDTO;
import com.smartuni.course.service.CourseRegistrationService;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "*")
public class CourseRegistrationController {

    @Autowired
    private CourseRegistrationService registrationService;

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<com.smartuni.course.dto.CourseRegistrationDTO>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByStudent(studentId));
    }

    @GetMapping("/student/{studentId}/semester/{semesterId}")
    public ResponseEntity<List<com.smartuni.course.dto.CourseRegistrationDTO>> getByStudentAndSemester(
            @PathVariable Long studentId, 
            @PathVariable Long semesterId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByStudentAndSemester(studentId, semesterId));
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<com.smartuni.course.dto.CourseRegistrationDTO>> getByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByClass(classId));
    }

    @PutMapping("/batch-save")
    public ResponseEntity<Void> updateGrades(@RequestBody List<com.smartuni.course.dto.CourseRegistrationDTO> dtos) {
        registrationService.updateGrades(dtos);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/lock/{classId}")
    public ResponseEntity<Void> lockGrades(@PathVariable Long classId) {
        registrationService.lockGrades(classId);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    public ResponseEntity<com.smartuni.course.dto.CourseRegistrationDTO> register(
            @RequestParam Long studentId, 
            @RequestParam Long classId) {
        return ResponseEntity.ok(registrationService.register(studentId, classId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> drop(@PathVariable Long id) {
        registrationService.drop(id);
        return ResponseEntity.ok().build();
    }
}

package com.smartuni.people.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.smartuni.people.dto.StudentDTO;
import com.smartuni.people.service.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public List<StudentDTO> searchStudents(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Integer enrollmentYear,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Double minGpa,
            @RequestParam(required = false) Double maxGpa
    ) {
        return studentService.searchStudents(searchTerm, classId, majorId, enrollmentYear, status, minGpa, maxGpa);
    }

    @GetMapping("/enrollment-years")
    public List<Integer> getEnrollmentYears() {
        return studentService.getDistinctEnrollmentYears();
    }

    @PostMapping
    public StudentDTO createStudent(@RequestBody StudentDTO studentDTO) {
        return studentService.createStudent(studentDTO);
    }

    @PutMapping("/{id}")
    public StudentDTO updateStudent(@PathVariable Long id, @RequestBody StudentDTO studentDTO) {
        return studentService.updateStudent(id, studentDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }
}

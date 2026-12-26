package com.smartuni.academic.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.smartuni.academic.dto.AdministrativeClassDTO;
import com.smartuni.academic.service.AdministrativeClassService;

@RestController
@RequestMapping("/api/classes")
public class ClassController {

    @Autowired
    private AdministrativeClassService administrativeClassService;

    @GetMapping
    public List<AdministrativeClassDTO> getAllClasses() {
        return administrativeClassService.getAllClasses();
    }

    @GetMapping("/advisor/{userId}")
    public List<AdministrativeClassDTO> getClassesByAdvisor(@PathVariable Long userId) {
        return administrativeClassService.getClassesByAdvisor(userId);
    }

    @PostMapping
    public AdministrativeClassDTO createClass(@RequestBody AdministrativeClassDTO dto) {
        return administrativeClassService.saveClass(dto);
    }

    @PutMapping("/{id}")
    public AdministrativeClassDTO updateClass(@PathVariable Long id, @RequestBody AdministrativeClassDTO dto) {
        return administrativeClassService.updateClass(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteClass(@PathVariable Long id) {
        administrativeClassService.deleteClass(id);
    }
}

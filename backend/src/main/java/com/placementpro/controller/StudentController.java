package com.placementpro.controller;

import com.placementpro.dto.StudentRequest;
import com.placementpro.entity.Student;
import com.placementpro.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(
            StudentService studentService) {

        this.studentService = studentService;
    }

    @GetMapping("/profile")
    public Student getProfile(Principal principal) {

        return studentService.getProfile(
                principal.getName());
    }

    @PutMapping("/profile")
    public Student updateProfile(
            Principal principal,
            @Valid @RequestBody StudentRequest request) {

        return studentService.updateProfile(
                principal.getName(), request);
    }
}
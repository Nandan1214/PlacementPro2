package com.placementpro.service;

import com.placementpro.entity.Student;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ResumeService {

    private final StudentService studentService;

    public ResumeService(StudentService studentService) {
        this.studentService = studentService;
    }

    public Map<String, Object> getResumeData(String username) {

        Student student = studentService.getProfile(username);

        Map<String, Object> resume = new LinkedHashMap<>();

        resume.put("username", student.getUsername());
        resume.put("branch", student.getBranch());
        resume.put("cgpa", student.getCgpa());
        resume.put("backlogs", student.getBacklogs());

        return resume;
    }
}
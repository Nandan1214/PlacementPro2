package com.placementpro.service;

import com.placementpro.dto.StudentRequest;
import com.placementpro.entity.Student;
import com.placementpro.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student getProfile(String username) {
        return studentRepository.findById(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student profile not found"));
    }

    public Student updateProfile(String username,
                                 StudentRequest request) {

        Student student = studentRepository.findById(username)
                .orElseGet(Student::new);

        student.setUsername(username);
        student.setBranch(request.getBranch());
        student.setCgpa(request.getCgpa());
        student.setBacklogs(request.getBacklogs());

        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public long countStudents() {
        return studentRepository.count();
    }
}
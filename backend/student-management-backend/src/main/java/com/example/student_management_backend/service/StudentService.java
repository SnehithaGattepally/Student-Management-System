package com.example.student_management_backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.student_management_backend.entity.Student;
import com.example.student_management_backend.exception.DuplicateEmailException;
import com.example.student_management_backend.exception.ResourceNotFoundException;
import com.example.student_management_backend.repository.StudentRepository;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public Student createStudent(Student student) {
        String normalizedEmail = student.getEmail().trim().toLowerCase();

        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("Email already exists.");
        }

        Student newStudent = new Student();
        newStudent.setFullName(student.getFullName().trim());
        newStudent.setEmail(normalizedEmail);
        newStudent.setCourse(student.getCourse().trim());
        newStudent.setAge(student.getAge());

        return studentRepository.save(newStudent);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    @Transactional
    public Student updateStudent(Long id, Student studentDetails) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String normalizedEmail = studentDetails.getEmail().trim().toLowerCase();
        Optional<Student> studentWithEmail = studentRepository.findByEmailIgnoreCase(normalizedEmail);

        if (studentWithEmail.isPresent() && !studentWithEmail.get().getId().equals(id)) {
            throw new DuplicateEmailException("Email already exists.");
        }

        existingStudent.setFullName(studentDetails.getFullName().trim());
        existingStudent.setEmail(normalizedEmail);
        existingStudent.setCourse(studentDetails.getCourse().trim());
        existingStudent.setAge(studentDetails.getAge());

        return studentRepository.save(existingStudent);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }

        studentRepository.deleteById(id);
    }
}

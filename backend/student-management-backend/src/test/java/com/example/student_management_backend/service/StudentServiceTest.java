package com.example.student_management_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.student_management_backend.entity.Student;
import com.example.student_management_backend.exception.DuplicateEmailException;
import com.example.student_management_backend.exception.ResourceNotFoundException;
import com.example.student_management_backend.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudent_savesNormalizedStudent() {
        Student input = new Student(null, "  Rahul Sharma  ", "  RAHUL@EXAMPLE.COM ", "  Java  ", 22);
        Student saved = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);

        when(studentRepository.existsByEmailIgnoreCase("rahul@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.createStudent(input);

        assertEquals(1L, result.getId());
        assertEquals("Rahul Sharma", result.getFullName());
        assertEquals("rahul@example.com", result.getEmail());
        assertEquals("Java", result.getCourse());
        assertEquals(22, result.getAge());
    }

    @Test
    void createStudent_throwsWhenEmailAlreadyExists() {
        Student input = new Student(null, "Rahul Sharma", "rahul@example.com", "Java", 22);
        when(studentRepository.existsByEmailIgnoreCase("rahul@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> studentService.createStudent(input));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void getAllStudents_returnsSortedStudents() {
        List<Student> students = List.of(
                new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22),
                new Student(2L, "Priya Sharma", "priya@example.com", "Angular", 23)
        );
        when(studentRepository.findAll(any(Sort.class))).thenReturn(students);

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        assertEquals("Rahul Sharma", result.get(0).getFullName());
    }

    @Test
    void getStudentById_returnsStudentWhenFound() {
        Student student = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals(1L, result.getId());
        assertEquals("rahul@example.com", result.getEmail());
    }

    @Test
    void getStudentById_throwsWhenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentById(99L));
    }

    @Test
    void updateStudent_updatesExistingStudent() {
        Student existing = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);
        Student details = new Student(null, "Rahul Kumar", "rahul@example.com", "Spring Boot", 23);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.findByEmailIgnoreCase("rahul@example.com")).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        Student result = studentService.updateStudent(1L, details);

        assertEquals("Rahul Kumar", result.getFullName());
        assertEquals("Spring Boot", result.getCourse());
        assertEquals(23, result.getAge());
    }

    @Test
    void updateStudent_throwsWhenEmailBelongsToAnotherStudent() {
        Student existing = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);
        Student other = new Student(2L, "Priya Sharma", "priya@example.com", "Angular", 23);
        Student details = new Student(null, "Rahul Sharma", "priya@example.com", "Java", 22);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.findByEmailIgnoreCase("priya@example.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateEmailException.class, () -> studentService.updateStudent(1L, details));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void updateStudent_throwsWhenStudentNotFound() {
        Student details = new Student(null, "Rahul Sharma", "rahul@example.com", "Java", 22);
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.updateStudent(99L, details));
    }

    @Test
    void deleteStudent_deletesWhenExists() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudent_throwsWhenNotFound() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> studentService.deleteStudent(99L));
        verify(studentRepository, never()).deleteById(99L);
    }
}

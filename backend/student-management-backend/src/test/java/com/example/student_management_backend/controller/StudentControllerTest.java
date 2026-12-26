package com.example.student_management_backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.student_management_backend.config.CorsConfig;
import com.example.student_management_backend.entity.Student;
import com.example.student_management_backend.exception.DuplicateEmailException;
import com.example.student_management_backend.exception.GlobalExceptionHandler;
import com.example.student_management_backend.exception.ResourceNotFoundException;
import com.example.student_management_backend.service.StudentService;

@WebMvcTest(StudentController.class)
@Import({ GlobalExceptionHandler.class, CorsConfig.class })
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void createStudent_returnsCreated() throws Exception {
        Student saved = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);
        when(studentService.createStudent(any(Student.class))).thenReturn(saved);

        String requestBody = """
                {
                  "fullName": "Rahul Sharma",
                  "email": "rahul@example.com",
                  "course": "Java",
                  "age": 22
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Rahul Sharma"))
                .andExpect(jsonPath("$.email").value("rahul@example.com"))
                .andExpect(jsonPath("$.course").value("Java"))
                .andExpect(jsonPath("$.age").value(22));
    }

    @Test
    void getAllStudents_returnsOk() throws Exception {
        List<Student> students = List.of(
                new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22),
                new Student(2L, "Priya Sharma", "priya@example.com", "Angular", 23)
        );
        when(studentService.getAllStudents()).thenReturn(students);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fullName").value("Rahul Sharma"))
                .andExpect(jsonPath("$[1].course").value("Angular"));
    }

    @Test
    void getStudentById_returnsOk() throws Exception {
        Student student = new Student(1L, "Rahul Sharma", "rahul@example.com", "Java", 22);
        when(studentService.getStudentById(1L)).thenReturn(student);

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("rahul@example.com"));
    }

    @Test
    void getStudentById_returnsNotFoundWhenMissing() throws Exception {
        when(studentService.getStudentById(99L))
                .thenThrow(new ResourceNotFoundException("Student not found with id: 99"));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }

    @Test
    void updateStudent_returnsOk() throws Exception {
        Student updated = new Student(1L, "Rahul Kumar", "rahul@example.com", "Spring Boot", 23);
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updated);

        String requestBody = """
                {
                  "fullName": "Rahul Kumar",
                  "email": "rahul@example.com",
                  "course": "Spring Boot",
                  "age": 23
                }
                """;

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Rahul Kumar"))
                .andExpect(jsonPath("$.course").value("Spring Boot"));
    }

    @Test
    void deleteStudent_returnsNoContent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteStudent_returnsNotFoundWhenMissing() throws Exception {
        doThrow(new ResourceNotFoundException("Student not found with id: 99"))
                .when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }

    @Test
    void createStudent_rejectsDuplicateEmail() throws Exception {
        when(studentService.createStudent(any(Student.class)))
                .thenThrow(new DuplicateEmailException("Email already exists."));

        String requestBody = """
                {
                  "fullName": "Rahul Sharma",
                  "email": "rahul@example.com",
                  "course": "Java",
                  "age": 22
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already exists."));
    }

    @Test
    void createStudent_rejectsInvalidFields() throws Exception {
        String requestBody = """
                {
                  "fullName": "",
                  "email": "not-an-email",
                  "course": "",
                  "age": 12
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.email").value("Please enter a valid email."))
                .andExpect(jsonPath("$.errors.course").value("Course is required."))
                .andExpect(jsonPath("$.errors.age").value("Age must be within the allowed range (16 to 100)."));
    }

    @Test
    void corsPreflight_allowsAngularOrigin() throws Exception {
        mockMvc.perform(options("/api/students")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }
}

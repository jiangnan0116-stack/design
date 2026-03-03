package com.design.student.controller;

import com.design.student.entity.Student;
import com.design.student.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
public class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private Student mockStudent;

    @BeforeEach
    void setUp() {
        mockStudent = new Student();
        mockStudent.setId(1L);
    }

    @Test
    void testList() throws Exception {
        Page<Student> page = new PageImpl<>(Collections.singletonList(mockStudent));
        when(studentService.getAllStudents(any(), any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/students")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testPage() throws Exception {
        Page<Student> page = new PageImpl<>(Collections.singletonList(mockStudent));
        when(studentService.getAllStudents(any(), any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/students/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddSuccess() throws Exception {
        when(studentService.saveStudent(any(Student.class))).thenReturn(mockStudent);

        mockMvc.perform(post("/students")
                .header("X-Role", "TEACHER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudent)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddForbidden() throws Exception {
        mockMvc.perform(post("/students")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudent)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetById() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(Optional.of(mockStudent));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSuccess() throws Exception {
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(mockStudent);

        mockMvc.perform(put("/students/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudent)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/students/1")
                .header("X-Role", "ADMIN"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetGenderStatistics() throws Exception {
        Object[] stat = new Object[] { "Male", 50 };
        when(studentService.getGenderStatistics()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/students/statistics/gender"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0][0]").value("Male"))
                .andExpect(jsonPath("$[0][1]").value(50));
    }

    @Test
    void testGetMajorStatistics() throws Exception {
        Object[] stat = new Object[] { "CS", 80 };
        when(studentService.getMajorStatistics()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/students/statistics/major"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0][0]").value("CS"))
                .andExpect(jsonPath("$[0][1]").value(80));
    }
}

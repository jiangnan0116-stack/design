package com.design.student.controller;

import com.design.student.entity.StudentCourse;
import com.design.student.service.StudentCourseService;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentCourseController.class)
public class StudentCourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentCourseService studentCourseService;

    @Autowired
    private ObjectMapper objectMapper;

    private StudentCourse mockStudentCourse;

    @BeforeEach
    void setUp() {
        mockStudentCourse = new StudentCourse();
        mockStudentCourse.setId(1L);
    }

    @Test
    void testList() throws Exception {
        Page<StudentCourse> page = new PageImpl<>(Collections.singletonList(mockStudentCourse));
        when(studentCourseService.getAll(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/scores")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testPage() throws Exception {
        Page<StudentCourse> page = new PageImpl<>(Collections.singletonList(mockStudentCourse));
        when(studentCourseService.getAll(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/scores/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddSuccess() throws Exception {
        when(studentCourseService.save(any(StudentCourse.class))).thenReturn(mockStudentCourse);

        mockMvc.perform(post("/scores")
                .header("X-Role", "TEACHER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudentCourse)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddForbidden() throws Exception {
        mockMvc.perform(post("/scores")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudentCourse)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetById() throws Exception {
        when(studentCourseService.getById(1L)).thenReturn(Optional.of(mockStudentCourse));

        mockMvc.perform(get("/scores/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSuccess() throws Exception {
        when(studentCourseService.update(eq(1L), any(StudentCourse.class))).thenReturn(mockStudentCourse);

        mockMvc.perform(put("/scores/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockStudentCourse)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        doNothing().when(studentCourseService).delete(1L);

        mockMvc.perform(delete("/scores/1")
                .header("X-Role", "TEACHER"))
                .andExpect(status().isOk());
    }
}

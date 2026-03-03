package com.design.student.controller;

import com.design.student.entity.Course;
import com.design.student.service.CourseService;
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

@WebMvcTest(CourseController.class)
public class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;

    @Autowired
    private ObjectMapper objectMapper;

    private Course mockCourse;

    @BeforeEach
    void setUp() {
        mockCourse = new Course();
        mockCourse.setId(1L);
    }

    @Test
    void testList() throws Exception {
        Page<Course> page = new PageImpl<>(Collections.singletonList(mockCourse));
        when(courseService.getAllCourses(any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/courses")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testPage() throws Exception {
        Page<Course> page = new PageImpl<>(Collections.singletonList(mockCourse));
        when(courseService.getAllCourses(any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/courses/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddSuccessTeacher() throws Exception {
        when(courseService.saveCourse(any(Course.class))).thenReturn(mockCourse);

        mockMvc.perform(post("/courses")
                .header("X-Role", "TEACHER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCourse)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddForbidden() throws Exception {
        mockMvc.perform(post("/courses")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCourse)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetById() throws Exception {
        when(courseService.getCourseById(1L)).thenReturn(Optional.of(mockCourse));

        mockMvc.perform(get("/courses/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSuccess() throws Exception {
        when(courseService.updateCourse(eq(1L), any(Course.class))).thenReturn(mockCourse);

        mockMvc.perform(put("/courses/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockCourse)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        doNothing().when(courseService).deleteCourse(1L);

        mockMvc.perform(delete("/courses/1")
                .header("X-Role", "TEACHER"))
                .andExpect(status().isOk());
    }
}

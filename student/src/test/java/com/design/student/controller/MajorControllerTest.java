package com.design.student.controller;

import com.design.student.entity.Major;
import com.design.student.service.MajorService;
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

@WebMvcTest(MajorController.class)
public class MajorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MajorService majorService;

    @Autowired
    private ObjectMapper objectMapper;

    private Major mockMajor;

    @BeforeEach
    void setUp() {
        mockMajor = new Major();
        mockMajor.setId(1L);
    }

    @Test
    void testList() throws Exception {
        when(majorService.getAllMajorsList(any(), any(), any())).thenReturn(Collections.singletonList(mockMajor));

        mockMvc.perform(get("/majors"))
                .andExpect(status().isOk());
    }

    @Test
    void testPage() throws Exception {
        Page<Major> page = new PageImpl<>(Collections.singletonList(mockMajor));
        when(majorService.getAllMajors(any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/majors/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddSuccess() throws Exception {
        when(majorService.saveMajor(any(Major.class))).thenReturn(mockMajor);

        mockMvc.perform(post("/majors")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockMajor)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddForbidden() throws Exception {
        mockMvc.perform(post("/majors")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockMajor)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetById() throws Exception {
        when(majorService.getMajorById(1L)).thenReturn(Optional.of(mockMajor));

        mockMvc.perform(get("/majors/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSuccess() throws Exception {
        when(majorService.updateMajor(eq(1L), any(Major.class))).thenReturn(mockMajor);

        mockMvc.perform(put("/majors/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockMajor)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        doNothing().when(majorService).deleteMajor(1L);

        mockMvc.perform(delete("/majors/1")
                .header("X-Role", "ADMIN"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStudentStatistics() throws Exception {
        Object[] stat = new Object[] { "MajorName", 20L };
        when(majorService.getStudentStatisticsByMajor()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/majors/statistics/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].major").value("MajorName"))
                .andExpect(jsonPath("$[0].count").value(20));
    }

    @Test
    void testGetStatistics() throws Exception {
        Object[] stat = new Object[] { "MajorName", 20L };
        when(majorService.getStudentStatisticsByMajor()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/majors/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].major").value("MajorName"))
                .andExpect(jsonPath("$[0].count").value(20));
    }
}

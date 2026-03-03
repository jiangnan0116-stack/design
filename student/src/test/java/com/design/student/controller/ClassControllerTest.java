package com.design.student.controller;

import com.design.student.entity.ClassEntity;
import com.design.student.service.ClassService;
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

@WebMvcTest(ClassController.class)
public class ClassControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClassService classService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClassEntity mockClass;

    @BeforeEach
    void setUp() {
        mockClass = new ClassEntity();
        mockClass.setId(1L);
    }

    @Test
    void testList() throws Exception {
        when(classService.getAllClassesList(any(), any(), any(), any())).thenReturn(Collections.singletonList(mockClass));

        mockMvc.perform(get("/classes"))
                .andExpect(status().isOk());
    }

    @Test
    void testPage() throws Exception {
        Page<ClassEntity> page = new PageImpl<>(Collections.singletonList(mockClass));
        when(classService.getAllClasses(any(), any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/classes/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddSuccess() throws Exception {
        when(classService.saveClass(any(ClassEntity.class))).thenReturn(mockClass);

        mockMvc.perform(post("/classes")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockClass)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddForbidden() throws Exception {
        mockMvc.perform(post("/classes")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockClass)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetById() throws Exception {
        when(classService.getClassById(1L)).thenReturn(Optional.of(mockClass));

        mockMvc.perform(get("/classes/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateSuccess() throws Exception {
        when(classService.updateClass(eq(1L), any(ClassEntity.class))).thenReturn(mockClass);

        mockMvc.perform(put("/classes/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockClass)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteSuccess() throws Exception {
        doNothing().when(classService).deleteClass(1L);

        mockMvc.perform(delete("/classes/1")
                .header("X-Role", "ADMIN"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetByMajor() throws Exception {
        when(classService.getClassesByMajor(1L)).thenReturn(Collections.singletonList(mockClass));

        mockMvc.perform(get("/classes/major/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStatistics() throws Exception {
        Object[] stat = new Object[] { "ClassName", 10L };
        when(classService.getClassStatistics()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/classes/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].className").value("ClassName"))
                .andExpect(jsonPath("$[0].count").value(10));
    }
}

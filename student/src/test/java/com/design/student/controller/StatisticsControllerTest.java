package com.design.student.controller;

import com.design.student.repository.ClassRepository;
import com.design.student.repository.MajorRepository;
import com.design.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatisticsController.class)
public class StatisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentRepository studentRepository;

    @MockBean
    private MajorRepository majorRepository;

    @MockBean
    private ClassRepository classRepository;

    @Test
    void testGetOverallStatistics() throws Exception {
        when(studentRepository.count()).thenReturn(100L);
        when(classRepository.count()).thenReturn(10L);
        when(majorRepository.count()).thenReturn(5L);
        when(studentRepository.getAverageAge()).thenReturn(20.5);

        mockMvc.perform(get("/statistics/overall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(100))
                .andExpect(jsonPath("$.totalClasses").value(10))
                .andExpect(jsonPath("$.totalMajors").value(5))
                .andExpect(jsonPath("$.avgAge").value(20.5));
    }

    @Test
    void testGetGenderStatistics() throws Exception {
        Object[] stat = new Object[] { "Male", 60L };
        when(studentRepository.countByGender()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/statistics/gender"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gender").value("Male"))
                .andExpect(jsonPath("$[0].count").value(60));
    }

    @Test
    void testGetMajorDistribution() throws Exception {
        Object[] stat = new Object[] { "CS", 40L };
        when(majorRepository.getStudentCountByMajor()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/statistics/major-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].major").value("CS"))
                .andExpect(jsonPath("$[0].count").value(40));
    }

    @Test
    void testGetClassDistribution() throws Exception {
        Object[] stat = new Object[] { "Class1", 30L };
        when(classRepository.getStudentCountByClass()).thenReturn(Collections.singletonList(stat));

        mockMvc.perform(get("/statistics/class-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].className").value("Class1"))
                .andExpect(jsonPath("$[0].count").value(30));
    }
}

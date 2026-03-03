package com.design.student.controller;

import com.design.student.entity.Admin;
import com.design.student.service.AdminService;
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

@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @Autowired
    private ObjectMapper objectMapper;

    private Admin mockAdmin;

    @BeforeEach
    void setUp() {
        mockAdmin = new Admin();
        mockAdmin.setId(1L);
        mockAdmin.setUsername("superadmin");
        mockAdmin.setPasswordHash("hashpassword");
        mockAdmin.setRole("ADMIN");
        mockAdmin.setStatus("启用");
    }

    @Test
    void testListAdmins() throws Exception {
        Page<Admin> page = new PageImpl<>(Collections.singletonList(mockAdmin));
        when(adminService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admins")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("superadmin"));
    }

    @Test
    void testPageAdmins() throws Exception {
        Page<Admin> page = new PageImpl<>(Collections.singletonList(mockAdmin));
        when(adminService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admins/page")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("superadmin"));
    }

    @Test
    void testAddAdmin() throws Exception {
        when(adminService.save(any(Admin.class))).thenReturn(mockAdmin);

        mockMvc.perform(post("/admins")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("superadmin"));
    }

    @Test
    void testLoginSuccess() throws Exception {
        when(adminService.login("superadmin", "hashpassword")).thenReturn(Optional.of(mockAdmin));

        mockMvc.perform(post("/admins/login")
                .param("username", "superadmin")
                .param("password", "hashpassword"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("superadmin"));
    }

    @Test
    void testLoginFailure() throws Exception {
        when(adminService.login("superadmin", "wrong")).thenReturn(Optional.empty());

        mockMvc.perform(post("/admins/login")
                .param("username", "superadmin")
                .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("用户名或密码错误"));
    }

    @Test
    void testGetAdminById() throws Exception {
        when(adminService.getById(1L)).thenReturn(Optional.of(mockAdmin));

        mockMvc.perform(get("/admins/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("superadmin"));
    }

    @Test
    void testGetAdminByIdNotFound() throws Exception {
        when(adminService.getById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/admins/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateAdmin() throws Exception {
        when(adminService.update(eq(1L), any(Admin.class))).thenReturn(mockAdmin);

        mockMvc.perform(put("/admins/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockAdmin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("superadmin"));
    }

    @Test
    void testDeleteAdmin() throws Exception {
        doNothing().when(adminService).delete(1L);

        mockMvc.perform(delete("/admins/1"))
                .andExpect(status().isOk());
    }
}

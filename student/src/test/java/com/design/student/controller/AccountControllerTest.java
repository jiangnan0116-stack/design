package com.design.student.controller;

import com.design.student.entity.Account;
import com.design.student.service.AccountService;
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

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("admin");
        mockAccount.setPassword("123456");
        mockAccount.setRole("ADMIN");
        mockAccount.setStatus("启用");
    }

    @Test
    void testLoginSuccess() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("password", "123456");

        when(accountService.login("admin", "123456")).thenReturn(Optional.of(mockAccount));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void testLoginFailure() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("password", "wrong");

        when(accountService.login("admin", "wrong")).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("用户名或密码错误"));
    }

    @Test
    void testChangePasswordSuccess() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("newPassword", "newpass");

        when(accountService.changePassword("admin", "newpass")).thenReturn(mockAccount);

        mockMvc.perform(post("/auth/change-password")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    void testChangePasswordWithoutAdminRole() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("newPassword", "newpass");

        mockMvc.perform(post("/auth/change-password")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("无权限"));
    }

    @Test
    void testListAccountsWithAdminRole() throws Exception {
        Page<Account> page = new PageImpl<>(Collections.singletonList(mockAccount));
        when(accountService.getAll(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/accounts")
                .header("X-Role", "ADMIN")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("admin"));
    }

    @Test
    void testListAccountsWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/accounts")
                .header("X-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void testAddAccountSuccess() throws Exception {
        when(accountService.save(any(Account.class))).thenReturn(mockAccount);

        mockMvc.perform(post("/accounts")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockAccount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void testAddAccountWithoutAdminRole() throws Exception {
        mockMvc.perform(post("/accounts")
                .header("X-Role", "STUDENT")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockAccount)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("无权限"));
    }

    @Test
    void testUpdateAccountSuccess() throws Exception {
        when(accountService.update(eq(1L), any(Account.class))).thenReturn(mockAccount);

        mockMvc.perform(put("/accounts/1")
                .header("X-Role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockAccount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void testDeleteAccountSuccess() throws Exception {
        doNothing().when(accountService).delete(1L);

        mockMvc.perform(delete("/accounts/1")
                .header("X-Role", "ADMIN"))
                .andExpect(status().isOk());
    }
}

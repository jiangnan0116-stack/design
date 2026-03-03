package com.design.student.controller;

import com.design.student.entity.Account;
import com.design.student.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        Optional<Account> account = accountService.login(username, password);
        if (account.isEmpty()) {
            return ResponseEntity.status(401).body("用户名或密码错误");
        }
        Account acc = account.get();
        Map<String, Object> res = new HashMap<>();
        res.put("username", acc.getUsername());
        res.put("role", acc.getRole());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/auth/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody Map<String, String> body) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        String username = body.getOrDefault("username", "");
        String newPassword = body.getOrDefault("newPassword", "");
        if (username.trim().isEmpty() || newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("用户名和新密码不能为空");
        }
        return ResponseEntity.ok(accountService.changePassword(username, newPassword));
    }

    @GetMapping("/accounts")
    public Page<Account> list(
            @RequestHeader(value = "X-Role", required = false) String roleHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        if (!"ADMIN".equals(roleHeader)) {
            return Page.empty();
        }
        Pageable pageable = PageRequest.of(page, size);
        return accountService.getAll(username, role, pageable);
    }

    @GetMapping("/accounts/page")
    public Page<Account> page(
            @RequestHeader(value = "X-Role", required = false) String roleHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        if (!"ADMIN".equals(roleHeader)) {
            return Page.empty();
        }
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return accountService.getAll(username, role, pageable);
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody Account account) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(accountService.save(account));
    }

    @PutMapping("/accounts/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody Account account) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(accountService.update(id, account));
    }

    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        accountService.delete(id);
        return ResponseEntity.ok().build();
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }
}

package com.design.student.controller;

import com.design.student.entity.Admin;
import com.design.student.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/admins")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public Page<Admin> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return adminService.getAll(pageable);
    }

    @GetMapping("/page")
    public Page<Admin> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return adminService.getAll(pageable);
    }

    @PostMapping
    public Admin add(@RequestBody Admin admin) {
        return adminService.save(admin);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        Optional<Admin> admin = adminService.login(username, password);
        if (admin.isEmpty()) {
            return ResponseEntity.status(401).body("用户名或密码错误");
        }
        return ResponseEntity.ok(admin.get());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Admin> get(@PathVariable Long id) {
        Optional<Admin> admin = adminService.getById(id);
        return admin.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Admin update(@PathVariable Long id, @RequestBody Admin admin) {
        return adminService.update(id, admin);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        adminService.delete(id);
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }
}

package com.design.student.service;

import com.design.student.entity.Admin;
import com.design.student.repository.AdminRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public Page<Admin> getAll(Pageable pageable) {
        return adminRepository.findAll(pageable);
    }

    public Admin save(Admin admin) {
        if (admin.getUsername() == null || admin.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (admin.getPasswordHash() == null || admin.getPasswordHash().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (adminRepository.existsByUsername(admin.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        return adminRepository.save(admin);
    }

    public Optional<Admin> getById(Long id) {
        return adminRepository.findById(id);
    }

    public Admin update(Long id, Admin admin) {
        if (!adminRepository.existsById(id)) {
            throw new IllegalArgumentException("管理员不存在");
        }
        admin.setId(id);
        return adminRepository.save(admin);
    }

    public void delete(Long id) {
        adminRepository.deleteById(id);
    }

    public Optional<Admin> login(String username, String password) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isEmpty()) {
            return Optional.empty();
        }
        Admin admin = adminOpt.get();
        if (!admin.getPasswordHash().equals(password)) {
            return Optional.empty();
        }
        admin.setLastLoginAt(LocalDateTime.now());
        return Optional.of(adminRepository.save(admin));
    }
}

package com.design.student.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "admin")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 登录名
     */
    @Column(nullable = false, unique = true)
    private String username;

    /**
     * 密码（暂存哈希/明文，后续可替换为加密）
     */
    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    /**
     * 角色：超级管理员/教务等
     */
    private String role;

    /**
     * 状态：启用/停用
     */
    private String status;

    /**
     * 最近登录时间
     */
    private LocalDateTime lastLoginAt;
}

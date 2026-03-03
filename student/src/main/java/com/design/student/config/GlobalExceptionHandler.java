package com.design.student.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(error("VALIDATION_ERROR", ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        String lower = message != null ? message.toLowerCase() : "";

        if (lower.contains("student_course")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("SCORE_DUPLICATE", "重复添加成绩"));
        }
        if (lower.contains("major") && (lower.contains("major_name") || lower.contains("uk_major_name"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("MAJOR_DUPLICATE", "专业名称已存在"));
        }
        if (lower.contains("class") && (lower.contains("class_name") || lower.contains("uk_class_name"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("CLASS_DUPLICATE", "班级名称已存在"));
        }
        if (lower.contains("course") && (lower.contains("course_code") || lower.contains("uk_course_code"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("COURSE_DUPLICATE", "课程代码已存在"));
        }
        if (lower.contains("student") && (lower.contains("student_no") || lower.contains("uk_student_no"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("STUDENT_DUPLICATE", "学号已存在"));
        }
        if (lower.contains("account") && (lower.contains("username") || lower.contains("uk_account_username"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error("ACCOUNT_DUPLICATE", "用户名已存在"));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error("DUPLICATE_ERROR", "数据重复"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error("INTERNAL_ERROR", "系统错误，请稍后重试"));
    }

    private Map<String, Object> error(String code, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("code", code);
        body.put("message", message);
        return body;
    }
}

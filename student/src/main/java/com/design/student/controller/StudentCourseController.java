package com.design.student.controller;

import com.design.student.entity.StudentCourse;
import com.design.student.service.StudentCourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/scores")
public class StudentCourseController {

    private final StudentCourseService studentCourseService;

    public StudentCourseController(StudentCourseService studentCourseService) {
        this.studentCourseService = studentCourseService;
    }

    @GetMapping
    public Page<StudentCourse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId) {
        Pageable pageable = PageRequest.of(page, size);
        return studentCourseService.getAll(studentId, courseId, pageable);
    }

    @GetMapping("/page")
    public Page<StudentCourse> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return studentCourseService.getAll(studentId, courseId, pageable);
    }

    @PostMapping
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody StudentCourse studentCourse) {
        if (!canEditScore(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(studentCourseService.save(studentCourse));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentCourse> get(@PathVariable Long id) {
        Optional<StudentCourse> studentCourse = studentCourseService.getById(id);
        return studentCourse.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody StudentCourse studentCourse) {
        if (!canEditScore(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(studentCourseService.update(id, studentCourse));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!canEditScore(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        studentCourseService.delete(id);
        return ResponseEntity.ok().build();
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }

    private boolean canEditScore(String role) {
        return "TEACHER".equals(role) || "ADMIN".equals(role);
    }
}

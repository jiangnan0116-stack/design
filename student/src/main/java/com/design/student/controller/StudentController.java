package com.design.student.controller;

import com.design.student.entity.Student;
import com.design.student.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public Page<Student> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className) {
        Pageable pageable = PageRequest.of(page, size);
        return studentService.getAllStudents(name, gender, major, className, pageable);
    }

    @GetMapping("/page")
    public Page<Student> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return studentService.getAllStudents(name, gender, major, className, pageable);
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }

    @PostMapping
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody Student student) {
        if (!canEditStudent(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(studentService.saveStudent(student));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> get(@PathVariable Long id) {
        Optional<Student> student = studentService.getStudentById(id);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody Student student) {
        if (!canEditStudent(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!canEditStudent(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        studentService.deleteStudent(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics/gender")
    public ResponseEntity<?> getGenderStatistics() {
        return ResponseEntity.ok(studentService.getGenderStatistics());
    }

    @GetMapping("/statistics/major")
    public ResponseEntity<?> getMajorStatistics() {
        return ResponseEntity.ok(studentService.getMajorStatistics());
    }

    private boolean canEditStudent(String role) {
        return "TEACHER".equals(role) || "ADMIN".equals(role);
    }
}

package com.design.student.controller;

import com.design.student.entity.Course;
import com.design.student.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public Page<Course> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Long majorId) {
        Pageable pageable = PageRequest.of(page, size);
        return courseService.getAllCourses(name, code, majorId, pageable);
    }

    @GetMapping("/page")
    public Page<Course> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Long majorId) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return courseService.getAllCourses(name, code, majorId, pageable);
    }

    @PostMapping
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody Course course) {
        if (!canEditCourse(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(courseService.saveCourse(course));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> get(@PathVariable Long id) {
        Optional<Course> course = courseService.getCourseById(id);
        return course.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody Course course) {
        if (!canEditCourse(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(courseService.updateCourse(id, course));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!canEditCourse(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        courseService.deleteCourse(id);
        return ResponseEntity.ok().build();
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }

    private boolean canEditCourse(String role) {
        return "TEACHER".equals(role) || "ADMIN".equals(role);
    }
}

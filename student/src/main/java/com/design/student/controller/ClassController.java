package com.design.student.controller;

import com.design.student.entity.ClassEntity;
import com.design.student.service.ClassService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @GetMapping
    public List<ClassEntity> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String majorName,
            @RequestParam(required = false) String college) {
        return classService.getAllClassesList(name, grade, majorName, college);
    }

    @GetMapping("/page")
    public Page<ClassEntity> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String majorName,
            @RequestParam(required = false) String college) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return classService.getAllClasses(name, grade, majorName, college, pageable);
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }

    @PostMapping
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody ClassEntity classEntity) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(classService.saveClass(classEntity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassEntity> get(@PathVariable Long id) {
        Optional<ClassEntity> classEntity = classService.getClassById(id);
        return classEntity.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody ClassEntity classEntity) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(classService.updateClass(id, classEntity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        classService.deleteClass(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<?> getByMajor(@PathVariable Long majorId) {
        return ResponseEntity.ok(classService.getClassesByMajor(majorId));
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        return ResponseEntity.ok(toKeyCountList(classService.getClassStatistics(), "className"));
    }

    private List<Map<String, Object>> toKeyCountList(List<Object[]> rows, String keyName) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new HashMap<>();
            item.put(keyName, row[0]);
            item.put("count", row[1]);
            list.add(item);
        }
        return list;
    }

    private boolean canEdit(String role) {
        return "TEACHER".equals(role) || "ADMIN".equals(role);
    }
}

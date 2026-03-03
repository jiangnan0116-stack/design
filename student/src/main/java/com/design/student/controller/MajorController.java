package com.design.student.controller;

import com.design.student.entity.Major;
import com.design.student.service.MajorService;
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
@RequestMapping("/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public List<Major> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String college) {
        return majorService.getAllMajorsList(name, code, college);
    }

    @GetMapping("/page")
    public Page<Major> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String college) {
        Pageable pageable = PageRequest.of(normalizePage(page), size);
        return majorService.getAllMajors(name, code, college, pageable);
    }

    private int normalizePage(int page) {
        return page > 0 ? page - 1 : 0;
    }

    @PostMapping
    public ResponseEntity<?> add(
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody Major major) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(majorService.saveMajor(major));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Major> get(@PathVariable Long id) {
        Optional<Major> major = majorService.getMajorById(id);
        return major.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id,
            @RequestBody Major major) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        return ResponseEntity.ok(majorService.updateMajor(id, major));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        if (!canEdit(role)) {
            return ResponseEntity.status(403).body("无权限");
        }
        majorService.deleteMajor(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics/students")
    public ResponseEntity<?> getStudentStatistics() {
        return ResponseEntity.ok(toKeyCountList(majorService.getStudentStatisticsByMajor(), "major"));
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        return ResponseEntity.ok(toKeyCountList(majorService.getStudentStatisticsByMajor(), "major"));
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

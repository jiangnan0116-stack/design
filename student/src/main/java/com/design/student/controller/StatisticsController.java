package com.design.student.controller;

import com.design.student.repository.ClassRepository;
import com.design.student.repository.MajorRepository;
import com.design.student.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StudentRepository studentRepository;
    private final MajorRepository majorRepository;
    private final ClassRepository classRepository;

    public StatisticsController(StudentRepository studentRepository,
                                MajorRepository majorRepository,
                                ClassRepository classRepository) {
        this.studentRepository = studentRepository;
        this.majorRepository = majorRepository;
        this.classRepository = classRepository;
    }

    @GetMapping("/overall")
    public ResponseEntity<?> getOverallStatistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalStudents", studentRepository.count());
        result.put("totalClasses", classRepository.count());
        result.put("totalMajors", majorRepository.count());
        Double avgAge = studentRepository.getAverageAge();
        result.put("avgAge", avgAge != null ? avgAge : 0);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/gender")
    public ResponseEntity<?> getGenderStatistics() {
        return ResponseEntity.ok(toKeyCountList(studentRepository.countByGender(), "gender"));
    }

    @GetMapping("/major-distribution")
    public ResponseEntity<?> getMajorDistribution() {
        return ResponseEntity.ok(toKeyCountList(majorRepository.getStudentCountByMajor(), "major"));
    }

    @GetMapping("/class-distribution")
    public ResponseEntity<?> getClassDistribution() {
        return ResponseEntity.ok(toKeyCountList(classRepository.getStudentCountByClass(), "className"));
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
}

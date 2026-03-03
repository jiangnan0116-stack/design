package com.design.student.service;

import com.design.student.entity.ClassEntity;
import com.design.student.entity.Student;
import com.design.student.repository.ClassRepository;
import com.design.student.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;

    public StudentService(StudentRepository studentRepository, ClassRepository classRepository) {
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
    }

    public Page<Student> getAllStudents(String name, String gender, String major, String className, Pageable pageable) {
        if (name != null || gender != null || major != null || className != null) {
            return studentRepository.findByNameGenderMajorClassName(
                name != null ? name : "",
                gender != null ? gender : "",
                major != null ? major : "",
                className != null ? className : "",
                pageable
            );
        }
        return studentRepository.findAll(pageable);
    }

    public Student saveStudent(Student student) {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("学生姓名不能为空");
        }
        if (student.getStudentNo() != null && studentRepository.existsByStudentNo(student.getStudentNo())) {
            throw new IllegalArgumentException("学号已存在");
        }
        applyClassMapping(student);
        return studentRepository.save(student);
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Student updateStudent(Long id, Student student) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("学生不存在");
        }
        student.setId(id);
        applyClassMapping(student);
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public List<Object[]> getGenderStatistics() {
        return studentRepository.countByGender();
    }

    public List<Object[]> getMajorStatistics() {
        return studentRepository.countByMajor();
    }

    private void applyClassMapping(Student student) {
        Long classId = student.getClassId();
        if (classId != null) {
            ClassEntity classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new IllegalArgumentException("班级不存在"));
            student.setClassEntity(classEntity);
        }
    }
}

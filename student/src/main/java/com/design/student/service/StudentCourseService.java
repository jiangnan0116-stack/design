package com.design.student.service;

import com.design.student.entity.Course;
import com.design.student.entity.Student;
import com.design.student.entity.StudentCourse;
import com.design.student.repository.CourseRepository;
import com.design.student.repository.StudentCourseRepository;
import com.design.student.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class StudentCourseService {

    private final StudentCourseRepository studentCourseRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentCourseService(StudentCourseRepository studentCourseRepository,
                                StudentRepository studentRepository,
                                CourseRepository courseRepository) {
        this.studentCourseRepository = studentCourseRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Page<StudentCourse> getAll(Long studentId, Long courseId, Pageable pageable) {
        return studentCourseRepository.findByFilters(
                studentId,
                courseId,
                pageable
        );
    }

    public StudentCourse save(StudentCourse studentCourse) {
        applyMappings(studentCourse);
        return studentCourseRepository.save(studentCourse);
    }

    public Optional<StudentCourse> getById(Long id) {
        return studentCourseRepository.findById(id);
    }

    public StudentCourse update(Long id, StudentCourse studentCourse) {
        if (!studentCourseRepository.existsById(id)) {
            throw new IllegalArgumentException("成绩记录不存在");
        }
        studentCourse.setId(id);
        applyMappings(studentCourse);
        return studentCourseRepository.save(studentCourse);
    }

    public void delete(Long id) {
        studentCourseRepository.deleteById(id);
    }

    private void applyMappings(StudentCourse studentCourse) {
        Long studentId = studentCourse.getStudentId();
        if (studentId != null) {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
            studentCourse.setStudent(student);
        }
        Long courseId = studentCourse.getCourseId();
        if (courseId != null) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("课程不存在"));
            studentCourse.setCourse(course);
        }
    }
}

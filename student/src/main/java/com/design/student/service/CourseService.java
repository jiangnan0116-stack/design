package com.design.student.service;

import com.design.student.entity.Course;
import com.design.student.entity.Major;
import com.design.student.repository.CourseRepository;
import com.design.student.repository.MajorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final MajorRepository majorRepository;

    public CourseService(CourseRepository courseRepository, MajorRepository majorRepository) {
        this.courseRepository = courseRepository;
        this.majorRepository = majorRepository;
    }

    public Page<Course> getAllCourses(String name, String code, Long majorId, Pageable pageable) {
        boolean hasFilters = (name != null && !name.trim().isEmpty())
                || (code != null && !code.trim().isEmpty())
                || (majorId != null);

        if (hasFilters) {
            return courseRepository.findByFilters(
                    name != null ? name : "",
                    code != null ? code : "",
                    majorId,
                    pageable
            );
        }
        return courseRepository.findAll(pageable);
    }

    public Course saveCourse(Course course) {
        if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (course.getCourseCode() == null || course.getCourseCode().trim().isEmpty()) {
            throw new IllegalArgumentException("课程代码不能为空");
        }
        if (courseRepository.existsByCourseCode(course.getCourseCode())) {
            throw new IllegalArgumentException("课程代码已存在");
        }
        applyMajorMapping(course);
        return courseRepository.save(course);
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Course updateCourse(Long id, Course course) {
        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("课程不存在");
        }
        course.setId(id);
        applyMajorMapping(course);
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    private void applyMajorMapping(Course course) {
        if (course.getMajorId() != null) {
            Major major = majorRepository.findById(course.getMajorId())
                    .orElseThrow(() -> new IllegalArgumentException("专业不存在"));
            course.setMajor(major);
            return;
        }
        if (course.getMajorName() != null && !course.getMajorName().trim().isEmpty()) {
            Major major = majorRepository.findByMajorName(course.getMajorName());
            if (major == null) {
                throw new IllegalArgumentException("专业不存在");
            }
            course.setMajor(major);
        }
    }
}

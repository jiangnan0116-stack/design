package com.design.student.repository;

import com.design.student.entity.StudentCourse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    @Query("SELECT sc FROM StudentCourse sc WHERE " +
           "(?1 IS NULL OR sc.student.id = ?1) AND " +
           "(?2 IS NULL OR sc.course.id = ?2)")
    Page<StudentCourse> findByFilters(Long studentId, Long courseId, Pageable pageable);
}

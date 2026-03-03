package com.design.student.repository;

import com.design.student.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCourseCode(String courseCode);

    @Query("SELECT c FROM Course c WHERE " +
           "(?1 = '' OR c.courseName LIKE %?1%) AND " +
           "(?2 = '' OR c.courseCode LIKE %?2%) AND " +
           "(?3 IS NULL OR c.major.id = ?3)")
    Page<Course> findByFilters(String name, String code, Long majorId, Pageable pageable);
}

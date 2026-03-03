package com.design.student.repository;

import com.design.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByStudentNo(String studentNo);
    
    @Query("SELECT s FROM Student s WHERE " +
           "(?1 = '' OR s.name LIKE %?1%) AND " +
           "(?2 = '' OR s.gender LIKE %?2%) AND " +
           "(?3 = '' OR s.major LIKE %?3%) AND " +
           "(?4 = '' OR s.classEntity.className LIKE %?4%)")
    Page<Student> findByNameGenderMajorClassName(
        String name, String gender, String major, String className, Pageable pageable);
    
    @Query("SELECT s.gender, COUNT(s) FROM Student s GROUP BY s.gender")
    List<Object[]> countByGender();
    
    @Query("SELECT s.major, COUNT(s) FROM Student s GROUP BY s.major")
    List<Object[]> countByMajor();

    @Query("SELECT AVG(s.age) FROM Student s")
    Double getAverageAge();
}

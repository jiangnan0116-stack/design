package com.design.student.repository;

import com.design.student.entity.ClassEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {
    
    Page<ClassEntity> findByClassNameContaining(String className, Pageable pageable);

    @Query("SELECT c FROM ClassEntity c WHERE " +
           "(?1 = '' OR c.className LIKE %?1%) AND " +
           "(?2 = '' OR c.grade LIKE %?2%) AND " +
           "(?3 = '' OR c.major.majorName LIKE %?3%) AND " +
           "c.major.id IN ?4")
    Page<ClassEntity> findByNameGradeMajorNameAndMajorIds(String name, String grade, String majorName, List<Long> majorIds, Pageable pageable);
    
    @Query("SELECT c FROM ClassEntity c WHERE c.major.id = :majorId")
    List<ClassEntity> findByMajorId(Long majorId);

    @Query("SELECT c.className, COUNT(s) FROM ClassEntity c LEFT JOIN c.students s GROUP BY c.id, c.className")
    List<Object[]> getStudentCountByClass();
    
    boolean existsByClassName(String className);
}

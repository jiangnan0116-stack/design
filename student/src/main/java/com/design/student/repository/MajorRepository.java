package com.design.student.repository;

import com.design.student.entity.Major;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MajorRepository extends JpaRepository<Major, Long> {
    
    Page<Major> findByMajorNameContaining(String majorName, Pageable pageable);

    @Query("SELECT m FROM Major m WHERE " +
           "(?1 = '' OR m.majorName LIKE %?1%) AND " +
           "(?2 = '' OR m.majorCode LIKE %?2%) AND " +
           "(?3 = '' OR m.college LIKE %?3%)")
    Page<Major> findByNameCodeCollege(String name, String code, String college, Pageable pageable);

    Major findByMajorName(String majorName);
    
    boolean existsByMajorName(String majorName);
    
    boolean existsByMajorCode(String majorCode);
    
    @Query("SELECT m.majorName, COUNT(s) FROM Major m LEFT JOIN m.classes c LEFT JOIN c.students s GROUP BY m.id, m.majorName")
    List<Object[]> getStudentCountByMajor();

    @Query("SELECT m.id FROM Major m WHERE (?1 = '' OR m.college LIKE %?1%)")
    List<Long> findIdsByCollege(String college);
}

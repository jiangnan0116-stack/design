package com.design.student.repository;

import com.design.student.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT a FROM Account a WHERE " +
           "(?1 = '' OR a.username LIKE %?1%) AND " +
           "(?2 = '' OR a.role = ?2)")
    Page<Account> findByFilters(String username, String role, Pageable pageable);
}

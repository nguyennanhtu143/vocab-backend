package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  @Query("SELECT u FROM User u WHERE " +
        "(:keyword IS NULL OR " +
        "LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
        "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
        "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
        "(:fromDate IS NULL OR u.createdAt >= :fromDate) AND " +
        "(:toDate IS NULL OR u.createdAt <= :toDate)")
  Page<User> filterUsers(
        @Param("keyword") String keyword,
        @Param("fromDate") Long fromDate,
        @Param("toDate") Long toDate,
        Pageable pageable);
} 
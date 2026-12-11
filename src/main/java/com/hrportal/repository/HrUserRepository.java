
package com.hrportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.HrUser;

@Repository
public interface HrUserRepository extends JpaRepository<HrUser, Long> {

    HrUser findByEmail(String email);

    boolean existsByEmail(String email);

    List<HrUser> findByStatusOrderByCreatedAtDesc(String status);

    // Counts HR users based on their registration status.
    long countByStatus(String status);
    
 // Fetches all HR accounts, showing the newest registrations first.
    List<HrUser> findAllByOrderByCreatedAtDesc();
}

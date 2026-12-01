
package com.hrportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.SuperAdmin;

@Repository
public interface SuperAdminRepository
        extends JpaRepository<SuperAdmin, Long> {

    // Find SuperAdmin using email
    SuperAdmin findByEmail(String email);

    // Check whether email already exists
    boolean existsByEmail(String email);
}


package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.OfficeLocation;

/**
 * Repository for managing company office location records.
 */
@Repository
public interface OfficeLocationRepository
        extends JpaRepository<OfficeLocation, Long> {

    /**
     * Finds the currently active office location.
     */
    Optional<OfficeLocation> findFirstByActiveTrue();
}

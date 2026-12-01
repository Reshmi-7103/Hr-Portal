
package com.hrportal.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Candidate;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    // CHECK EMAIL ALREADY EXISTS
    boolean existsByEmail(String email);

    // FIND CANDIDATE BY EMAIL
    Optional<Candidate> findByEmail(String email);

    // SEARCH CANDIDATES BY NAME
    List<Candidate> findByFullNameContainingIgnoreCase(String fullName);

    // FIND CANDIDATES BY CITY
    List<Candidate> findByCityIgnoreCase(String city);

    // FIND CANDIDATES BY ACCOUNT STATUS
    List<Candidate> findByAccountStatus(String accountStatus);

}


package com.hrportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.JobApplication;

/**
 * Repository for managing candidate job applications.
 */
@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Get all applications submitted by a candidate
    List<JobApplication> findByCandidateIdOrderByAppliedAtDesc(Long candidateId);

    // Get all applications received for a particular job
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    // Check whether a candidate has already applied for a job
    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    // Find a candidate's application for a specific job
    Optional<JobApplication> findByCandidateIdAndJobId(Long candidateId, Long jobId);

    // Get applications by their current status
    List<JobApplication> findByApplicationStatusOrderByAppliedAtDesc(String applicationStatus);
}

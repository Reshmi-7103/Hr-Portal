
package com.hrportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Fetch applications only for jobs posted by a particular HR
    List<JobApplication> findByJob_HrUser_IdOrderByAppliedAtDesc(Long hrUserId);

    /**
     * Search and filter applications belonging to a specific HR user.
     * Empty values mean that the corresponding filter is not applied.
     */
    @Query("""
        SELECT a
        FROM JobApplication a
        WHERE a.job.hrUser.id = :hrUserId
        AND (:jobId = 0 OR a.job.id = :jobId)
        AND (:status = '' OR LOWER(a.applicationStatus) = LOWER(:status))
        AND (
            :searchTerm = ''
            OR LOWER(a.candidate.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(a.candidate.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(a.job.jobTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        )
        ORDER BY a.appliedAt DESC
        """)
    List<JobApplication> searchHrApplications(
            @Param("hrUserId") Long hrUserId,
            @Param("jobId") Long jobId,
            @Param("status") String status,
            @Param("searchTerm") String searchTerm);

    /**
     * Search and filter HR applications with pagination and dynamic sorting.
     */
    @Query("""
        SELECT a
        FROM JobApplication a
        WHERE a.job.hrUser.id = :hrUserId
        AND (:jobId = 0 OR a.job.id = :jobId)
        AND (:status = '' OR LOWER(a.applicationStatus) = LOWER(:status))
        AND (
            :searchTerm = ''
            OR LOWER(a.candidate.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(a.candidate.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(a.job.jobTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        )
        """)
    Page<JobApplication> searchHrApplicationsPaginated(
            @Param("hrUserId") Long hrUserId,
            @Param("jobId") Long jobId,
            @Param("status") String status,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);
}

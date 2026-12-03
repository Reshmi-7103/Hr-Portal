
package com.hrportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Interview;

/**
 * Repository for managing interview records.
 */
@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    /**
     * Fetch all interviews scheduled by a particular HR.
     */
    List<Interview> findByHrUserIdOrderByInterviewDateAscInterviewTimeAsc(Long hrUserId);

    /**
     * Fetch all interviews associated with a candidate.
     */
    List<Interview> findByJobApplicationCandidateIdOrderByInterviewDateAscInterviewTimeAsc(Long candidateId);

    /**
     * Fetch all interviews for a particular job application.
     */
    List<Interview> findByJobApplicationIdOrderByInterviewDateAscInterviewTimeAsc(Long applicationId);

    /**
     * Check whether an application already has an interview.
     */
    boolean existsByJobApplicationIdAndInterviewStatus(
            Long applicationId, String interviewStatus);
}

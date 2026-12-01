
package com.hrportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Resume;

/**
 * Repository for managing candidate resume records.
 */
@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // Fetch all resume versions of a candidate, newest first.
    List<Resume> findByCandidateIdOrderByUploadedAtDesc(Long candidateId);

    // Fetch the latest active resume of a candidate.
    Optional<Resume> findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(Long candidateId);

    // Fetch the highest uploaded resume version.
    Optional<Resume> findTopByCandidateIdOrderByVersionDesc(Long candidateId);

    // Check whether a resume belongs to a particular candidate.
    boolean existsByIdAndCandidateId(Long resumeId, Long candidateId);

    // Fetch a resume only if it belongs to the given candidate.
    Optional<Resume> findByIdAndCandidateId(Long resumeId, Long candidateId);
}

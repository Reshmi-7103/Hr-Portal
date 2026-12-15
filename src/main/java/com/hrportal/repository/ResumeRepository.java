
package com.hrportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Resume;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // Fetch only non-deleted resume versions, newest first.
    List<Resume> findByCandidateIdAndDeletedFalseOrderByUploadedAtDesc(Long candidateId);

    // Fetch the latest active and non-deleted resume.
    Optional<Resume> findFirstByCandidateIdAndActiveTrueAndDeletedFalseOrderByUploadedAtDesc(
            Long candidateId);

    // Fetch the highest uploaded non-deleted resume version.
    Optional<Resume> findTopByCandidateIdAndDeletedFalseOrderByVersionDesc(Long candidateId);

    // Check whether a non-deleted resume belongs to a candidate.
    boolean existsByIdAndCandidateIdAndDeletedFalse(Long resumeId, Long candidateId);

    // Fetch a non-deleted resume belonging to the candidate.
    Optional<Resume> findByIdAndCandidateIdAndDeletedFalse(Long resumeId, Long candidateId);

    // Fetch all resume versions, including deleted ones (for internal history).
    List<Resume> findByCandidateIdOrderByUploadedAtDesc(Long candidateId);

    // Existing ownership lookup, including deleted records.
    Optional<Resume> findByIdAndCandidateId(Long resumeId, Long candidateId);

    // Existing highest-version lookup, including deleted records.
    Optional<Resume> findTopByCandidateIdOrderByVersionDesc(Long candidateId);
}


package com.hrportal.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.Job;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatus(String status);

    List<Job> findByDepartmentIgnoreCase(String department);

    List<Job> findByEmploymentTypeIgnoreCase(String employmentType);

    List<Job> findByJobTitleContainingIgnoreCase(String jobTitle);

    Page<Job> findByStatus(String status, Pageable pageable);

    // Get all jobs posted by a particular HR, including OPEN and CLOSED jobs.
    List<Job> findByHrUser_EmailOrderByCreatedAtDesc(String email);
}

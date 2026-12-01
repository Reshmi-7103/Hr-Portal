package com.hrportal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.HrRegistrationDraft;

@Repository
public interface HrRegistrationDraftRepository
        extends JpaRepository<HrRegistrationDraft, Long> {

    Optional<HrRegistrationDraft> findByEmail(String email);

    boolean existsByEmail(String email);

    void deleteByEmail(String email);
}


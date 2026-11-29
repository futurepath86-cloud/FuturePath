package com.futurepath.repository;

import com.futurepath.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // All published jobs
    List<Job> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);

    // Jobs for During College or After College
    List<Job> findByOpportunityStageIgnoreCaseAndStatusIgnoreCaseOrderByCreatedAtDesc(
        String opportunityStage,
        String status
    );

    // Jobs by category
    List<Job> findByCategoryIgnoreCaseAndStatusIgnoreCaseOrderByCreatedAtDesc(
        String category,
        String status
    );

    // Search by job title or company
    List<Job> findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(
        String title,
        String company
    );

    // Find externally imported jobs to prevent duplicates
    Optional<Job> findByExternalSourceAndExternalId(
        String externalSource,
        String externalId
    );
}
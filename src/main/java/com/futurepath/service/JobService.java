package com.futurepath.service;

import com.futurepath.model.Job;
import com.futurepath.repository.JobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // Retrieve all published After College jobs
    public List<Job> getPublishedJobs() {
        return getAfterCollegeJobs();
    }

    // Retrieve published After College opportunities
    public List<Job> getAfterCollegeJobs() {
        return jobRepository
                .findByOpportunityStageIgnoreCaseAndStatusIgnoreCaseOrderByCreatedAtDesc(
                        "AFTER_COLLEGE",
                        "PUBLISHED"
                );
    }

    // Search After College jobs only
    public List<Job> searchJobsByStage(String stage, String keyword) {

        if (stage != null
                && !stage.isBlank()
                && !"AFTER_COLLEGE".equalsIgnoreCase(stage.trim())) {
            return List.of();
        }

        List<Job> jobs = getAfterCollegeJobs();

        if (keyword == null || keyword.isBlank()) {
            return jobs;
        }

        String searchTerm = keyword.trim().toLowerCase(Locale.ROOT);

        return jobs.stream()
                .filter(job ->
                        contains(job.getTitle(), searchTerm)
                        || contains(job.getCompany(), searchTerm)
                        || contains(job.getCategory(), searchTerm)
                        || contains(job.getLocation(), searchTerm)
                        || contains(job.getDescription(), searchTerm)
                        || contains(job.getJobType(), searchTerm)
                        || contains(job.getExternalSource(), searchTerm)
                )
                .toList();
    }

    private boolean contains(String value, String keyword) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    // Retrieve published jobs by category
    public List<Job> getJobsByCategory(String category) {

        return jobRepository
                .findByCategoryIgnoreCaseAndStatusIgnoreCaseOrderByCreatedAtDesc(
                        category,
                        "PUBLISHED"
                )
                .stream()
                .filter(job ->
                        "AFTER_COLLEGE".equalsIgnoreCase(
                                job.getOpportunityStage()
                        )
                )
                .toList();
    }

    // Search published After College jobs by title or company
    public List<Job> searchPublishedJobs(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAfterCollegeJobs();
        }

        String searchTerm = keyword.trim();

        return jobRepository
                .findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(
                        searchTerm,
                        searchTerm
                )
                .stream()
                .filter(job ->
                        "PUBLISHED".equalsIgnoreCase(job.getStatus())
                        && "AFTER_COLLEGE".equalsIgnoreCase(
                                job.getOpportunityStage()
                        )
                )
                .toList();
    }

    // Retrieve a published After College job by ID
    public Job getPublishedJobById(Long id) {

        return jobRepository.findById(id)
                .filter(job ->
                        "PUBLISHED".equalsIgnoreCase(job.getStatus())
                        && "AFTER_COLLEGE".equalsIgnoreCase(
                                job.getOpportunityStage()
                        )
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job listing not found."
                        )
                );
    }

    // Create a job listing as pending
    @Transactional
    public Job createJob(Job job) {

        job.setStatus("PENDING");
        job.setOpportunityStage("AFTER_COLLEGE");

        return jobRepository.save(job);
    }

    // Publish a pending job
    @Transactional
    public Job publishJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job listing not found."
                        )
                );

        job.setOpportunityStage("AFTER_COLLEGE");
        job.setStatus("PUBLISHED");

        return jobRepository.save(job);
    }

    // Update an existing job
    @Transactional
    public Job updateJob(Long id, Job updatedJob) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job listing not found."
                        )
                );

        job.setTitle(updatedJob.getTitle());
        job.setCompany(updatedJob.getCompany());
        job.setCategory(updatedJob.getCategory());

        // All job listings are After College
        job.setOpportunityStage("AFTER_COLLEGE");

        job.setJobType(updatedJob.getJobType());
        job.setLocation(updatedJob.getLocation());
        job.setWorkArrangement(updatedJob.getWorkArrangement());
        job.setSalary(updatedJob.getSalary());
        job.setDescription(updatedJob.getDescription());
        job.setQualifications(updatedJob.getQualifications());
        job.setApplicationUrl(updatedJob.getApplicationUrl());
        job.setSourcePostUrl(updatedJob.getSourcePostUrl());
        job.setSourcePostedAt(updatedJob.getSourcePostedAt());

        return jobRepository.save(job);
    }

    // Archive a job listing
    @Transactional
    public Job archiveJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job listing not found."
                        )
                );

        job.setStatus("ARCHIVED");

        return jobRepository.save(job);
    }
}
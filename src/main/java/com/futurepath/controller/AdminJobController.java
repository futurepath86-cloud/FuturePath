
package com.futurepath.controller;

import com.futurepath.model.Job;
import com.futurepath.repository.JobRepository;
import com.futurepath.service.JobService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/jobs")
public class AdminJobController {

    private final JobService jobService;
    private final JobRepository jobRepository;

    public AdminJobController(
            JobService jobService,
            JobRepository jobRepository) {
        this.jobService = jobService;
        this.jobRepository = jobRepository;
    }

    private boolean isAdminAuthenticated(HttpSession session) {
        return Boolean.TRUE.equals(
                session.getAttribute("adminAuthenticated")
        );
    }

    // VIEW ALL JOB LISTINGS
    @GetMapping
    public ResponseEntity<?> getAllJobs(HttpSession session) {

        if (!isAdminAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Administrator login required.");
        }

        return ResponseEntity.ok(jobRepository.findAll());
    }

    // CREATE JOB LISTING
    @PostMapping
    public ResponseEntity<?> createJob(
            @RequestBody Job job,
            HttpSession session) {

        if (!isAdminAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Administrator login required.");
        }

        if (job.getTitle() == null || job.getTitle().isBlank()
                || job.getCompany() == null || job.getCompany().isBlank()
                || job.getCategory() == null || job.getCategory().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Job title, company, and category are required.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(job));
    }

    // PUBLISH JOB LISTING
    @PutMapping("/{id}/publish")
    public ResponseEntity<?> publishJob(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdminAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Administrator login required.");
        }

        try {
            return ResponseEntity.ok(jobService.publishJob(id));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }

    // UPDATE JOB LISTING
    @PutMapping("/{id}")
    public ResponseEntity<?> updateJob(
            @PathVariable Long id,
            @RequestBody Job updatedJob,
            HttpSession session) {

        if (!isAdminAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Administrator login required.");
        }

        try {
            return ResponseEntity.ok(
                    jobService.updateJob(id, updatedJob)
            );

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }

    // ARCHIVE JOB LISTING
    @PutMapping("/{id}/archive")
    public ResponseEntity<?> archiveJob(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdminAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Administrator login required.");
        }

        try {
            return ResponseEntity.ok(jobService.archiveJob(id));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }
}

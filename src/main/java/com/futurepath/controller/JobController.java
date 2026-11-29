package com.futurepath.controller;

import com.futurepath.model.Job;
import com.futurepath.service.JobService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    private boolean isStudentAuthenticated(HttpSession session) {
        return Boolean.TRUE.equals(
                session.getAttribute("studentAuthenticated")
        ) && session.getAttribute("studentId") != null;
    }

    // GET ALL PUBLISHED AFTER COLLEGE JOBS
    @GetMapping
    public ResponseEntity<?> getPublishedJobs(HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(jobService.getPublishedJobs());
    }

    // GET AFTER COLLEGE OPPORTUNITIES
    @GetMapping("/after-college")
    public ResponseEntity<?> getAfterCollegeJobs(HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(jobService.getAfterCollegeJobs());
    }

    // SEARCH PUBLISHED AFTER COLLEGE JOBS
    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(
            @RequestParam String keyword,
            HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(
                jobService.searchPublishedJobs(keyword)
        );
    }

    // SEARCH AFTER COLLEGE JOBS BY STAGE
    @GetMapping("/search/stage")
    public ResponseEntity<?> searchJobsByStage(
            @RequestParam String stage,
            @RequestParam(required = false) String keyword,
            HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        if (!"AFTER_COLLEGE".equalsIgnoreCase(stage)) {
            return ResponseEntity.badRequest()
                    .body("Only After College opportunities are available.");
        }

        return ResponseEntity.ok(
                jobService.searchJobsByStage(stage, keyword)
        );
    }

    // FILTER AFTER COLLEGE JOBS BY CATEGORY
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getJobsByCategory(
            @PathVariable String category,
            HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(
                jobService.getJobsByCategory(category)
        );
    }

    // GET JOB DETAILS
    @GetMapping("/{id}")
    public ResponseEntity<?> getJobDetails(
            @PathVariable Long id,
            HttpSession session) {

        if (!isStudentAuthenticated(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            Job job = jobService.getPublishedJobById(id);
            return ResponseEntity.ok(job);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }
}
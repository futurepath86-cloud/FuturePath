
package com.futurepath.controller;

import com.futurepath.service.JobApplicationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(
            JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    private Long getAuthenticatedStudentId(HttpSession session) {
        if (!Boolean.TRUE.equals(
                session.getAttribute("studentAuthenticated"))) {
            return null;
        }

        Object studentId = session.getAttribute("studentId");

        return studentId instanceof Long ? (Long) studentId : null;
    }

    // TRACK A JOB APPLICATION
    @PostMapping("/{jobId}")
    public ResponseEntity<?> applyForJob(
            @PathVariable Long jobId,
            HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(applicationService.applyForJob(studentId, jobId));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(exception.getMessage());
        }
    }

    // VIEW STUDENT APPLICATIONS
    @GetMapping
    public ResponseEntity<?> getApplications(HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(
                applicationService.getStudentApplications(studentId)
        );
    }

    // UPDATE APPLICATION STATUS
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long applicationId,
            @RequestParam String status,
            HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            return ResponseEntity.ok(
                    applicationService.updateApplicationStatus(
                            studentId, applicationId, status
                    )
            );

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(exception.getMessage());
        }
    }

    // REMOVE APPLICATION TRACKING
    @DeleteMapping("/{applicationId}")
    public ResponseEntity<?> removeApplication(
            @PathVariable Long applicationId,
            HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            applicationService.removeApplication(
                    studentId, applicationId
            );

            return ResponseEntity.ok(
                    "Application tracking removed successfully."
            );

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }
}


package com.futurepath.controller;

import com.futurepath.service.SavedJobService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs/saved")
public class SavedJobController {

    private final SavedJobService savedJobService;

    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    private Long getAuthenticatedStudentId(HttpSession session) {
        if (!Boolean.TRUE.equals(
                session.getAttribute("studentAuthenticated"))) {
            return null;
        }

        Object studentId = session.getAttribute("studentId");

        return studentId instanceof Long ? (Long) studentId : null;
    }

    // SAVE A JOB
    @PostMapping("/{jobId}")
    public ResponseEntity<?> saveJob(
            @PathVariable Long jobId,
            HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedJobService.saveJob(studentId, jobId));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(exception.getMessage());
        }
    }

    // VIEW SAVED JOBS
    @GetMapping
    public ResponseEntity<?> getSavedJobs(HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        return ResponseEntity.ok(
                savedJobService.getSavedJobs(studentId)
        );
    }

    // REMOVE A SAVED JOB
    @DeleteMapping("/{jobId}")
    public ResponseEntity<?> removeSavedJob(
            @PathVariable Long jobId,
            HttpSession session) {

        Long studentId = getAuthenticatedStudentId(session);

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in as a student.");
        }

        try {
            savedJobService.removeSavedJob(studentId, jobId);
            return ResponseEntity.ok("Saved job removed successfully.");

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(exception.getMessage());
        }
    }
}

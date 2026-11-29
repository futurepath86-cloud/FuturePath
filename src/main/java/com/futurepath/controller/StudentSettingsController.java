package com.futurepath.controller;

import com.futurepath.model.Student;
import com.futurepath.repository.StudentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/student/settings")
public class StudentSettingsController {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentSettingsController(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GET SETTINGS
    @GetMapping
    public ResponseEntity<?> getSettings(HttpSession session) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return unauthorized();
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            return notFound();
        }

        Student student = optionalStudent.get();

        return ResponseEntity.ok(Map.of(
                "theme", defaultValue(student.getTheme(), "light"),
                "accentColor", defaultValue(student.getAccentColor(), "purple"),
                "language", defaultValue(student.getLanguage(), "en")
        ));
    }

    // UPDATE SETTINGS
    @PutMapping
    public ResponseEntity<?> updateSettings(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return unauthorized();
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            return notFound();
        }

        Student student = optionalStudent.get();

        String theme = request.get("theme");
        String accentColor = request.get("accentColor");
        String language = request.get("language");

        if (theme != null) {
            if (!theme.equals("light") && !theme.equals("dark")) {
                return badRequest("Invalid theme.");
            }

            student.setTheme(theme);
        }

        if (accentColor != null) {
            if (!accentColor.matches(
                    "purple|blue|green|pink|orange")) {
                return badRequest("Invalid accent color.");
            }

            student.setAccentColor(accentColor);
        }

        if (language != null) {
            if (!language.equals("en") && !language.equals("fil")) {
                return badRequest("Invalid language.");
            }

            student.setLanguage(language);
        }

        studentRepository.save(student);

        return ResponseEntity.ok(
                Map.of("message", "Settings saved successfully.")
        );
    }

    // CHANGE PASSWORD
    @PutMapping("/password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return unauthorized();
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            return notFound();
        }

        Student student = optionalStudent.get();

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");
        String confirmPassword = request.get("confirmPassword");

        if (currentPassword == null || currentPassword.isBlank()
                || newPassword == null || newPassword.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()) {

            return badRequest("Please complete all password fields.");
        }

        if (student.getPasswordHash() == null
                || !passwordEncoder.matches(
                        currentPassword,
                        student.getPasswordHash())) {

            return badRequest("Current password is incorrect.");
        }

        if (newPassword.length() < 8) {
            return badRequest(
                    "Your new password must contain at least 8 characters."
            );
        }

        if (!newPassword.equals(confirmPassword)) {
            return badRequest("New passwords do not match.");
        }

        if (passwordEncoder.matches(
                newPassword, student.getPasswordHash())) {

            return badRequest(
                    "Your new password must be different from your current password."
            );
        }

        student.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        studentRepository.save(student);

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully.")
        );
    }

    // SESSION VALIDATION
    private Long getStudentId(HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("studentAuthenticated"))) {
            return null;
        }

        Object id = session.getAttribute("studentId");

        if (id instanceof Long) {
            return (Long) id;
        }

        return null;
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please log in first."));
    }

    private ResponseEntity<?> notFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Student account not found."));
    }

    private ResponseEntity<?> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", message));
    }
}
package com.futurepath.controller;

import com.futurepath.model.Student;
import com.futurepath.repository.StudentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/student/profile")
public class StudentProfileController {

    private final StudentRepository studentRepository;

    public StudentProfileController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // GET STUDENT PROFILE
    @GetMapping
    public ResponseEntity<?> getProfile(HttpSession session) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return unauthorized();
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Student account not found."));
        }

        return ResponseEntity.ok(buildProfileResponse(optionalStudent.get()));
    }

    // UPDATE STUDENT PROFILE
    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return unauthorized();
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Student account not found."));
        }

        Student student = optionalStudent.get();

        String fullName = clean(request.get("fullName"));
        String email = clean(request.get("email"));

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Full name and email are required."));
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please enter a valid email address."));
        }

        Optional<Student> existingStudent =
                studentRepository.findByEmailIgnoreCase(email);

        if (existingStudent.isPresent()
                && !existingStudent.get().getId().equals(studentId)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "This email address is already being used."));
        }

        student.setFullName(fullName);
        student.setEmail(email);

        student.setPhoneNumber(clean(request.get("phoneNumber")));
        student.setAddress(clean(request.get("address")));
        student.setBio(clean(request.get("bio")));

        student.setSchool(clean(request.get("school")));
        student.setCourse(clean(request.get("course")));
        student.setGraduationYear(clean(request.get("graduationYear")));
        student.setSkills(clean(request.get("skills")));

        Student savedStudent = studentRepository.save(student);

        // Keep the session name updated after a profile change.
        session.setAttribute("studentName", savedStudent.getFullName());

        return ResponseEntity.ok(buildProfileResponse(savedStudent));
    }

    // BUILD PROFILE RESPONSE
    private Map<String, Object> buildProfileResponse(Student student) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", student.getId());
        response.put("fullName", student.getFullName());
        response.put("email", student.getEmail());

        response.put("phoneNumber", student.getPhoneNumber());
        response.put("address", student.getAddress());
        response.put("bio", student.getBio());

        response.put("school", student.getSchool());
        response.put("course", student.getCourse());
        response.put("graduationYear", student.getGraduationYear());
        response.put("skills", student.getSkills());

        return response;
    }

    // GET AUTHENTICATED STUDENT ID
    private Long getStudentId(HttpSession session) {

        Boolean authenticated =
                (Boolean) session.getAttribute("studentAuthenticated");

        Object id = session.getAttribute("studentId");

        if (!Boolean.TRUE.equals(authenticated) || !(id instanceof Long)) {
            return null;
        }

        return (Long) id;
    }

    // CLEAN INPUT
    private String clean(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }

    // UNAUTHORIZED RESPONSE
    private ResponseEntity<?> unauthorized() {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Please log in to access your profile."));
    }
}
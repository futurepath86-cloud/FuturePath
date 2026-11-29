
package com.futurepath.controller;

import com.futurepath.model.Student;
import com.futurepath.repository.StudentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StudentAuthController {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentAuthController(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // SHOW REGISTRATION PAGE
    @GetMapping("/student/register")
    public String showRegistration() {
        return "student-register";
    }

    // PROCESS STUDENT REGISTRATION
    @PostMapping("/student/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String course,
            @RequestParam(required = false) String school,
            Model model) {

        fullName = fullName.trim();
        email = email.trim();

        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Please complete all required fields.");
            return "student-register";
        }

        if (password.length() < 8) {
            model.addAttribute("error", "Password must be at least 8 characters.");
            return "student-register";
        }

        if (studentRepository.existsByEmailIgnoreCase(email)) {
            model.addAttribute("error",
                    "This email address is already registered.");
            return "student-register";
        }

        Student student = new Student();

        student.setFullName(fullName);
        student.setEmail(email);
        student.setPasswordHash(passwordEncoder.encode(password));
        student.setCourse(course == null || course.isBlank()
                ? null : course.trim());
        student.setSchool(school == null || school.isBlank()
                ? null : school.trim());
        student.setAccountStatus("ACTIVE");

        studentRepository.save(student);

        return "redirect:/student/login?registered";
    }

    // SHOW LOGIN PAGE
    @GetMapping("/student/login")
    public String showLogin() {
        return "student-login";
    }

    // PROCESS STUDENT LOGIN
    @PostMapping("/student/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Student student = studentRepository
                .findByEmailIgnoreCase(email.trim())
                .orElse(null);

        if (student == null
                || student.getPasswordHash() == null
                || !passwordEncoder.matches(
                        password, student.getPasswordHash())) {

            model.addAttribute("error",
                    "Invalid email or password.");
            return "student-login";
        }

        if (!"ACTIVE".equalsIgnoreCase(student.getAccountStatus())) {
            model.addAttribute("error",
                    "Your account is currently suspended. Please contact the administrator.");
            return "student-login";
        }

        session.setAttribute("studentAuthenticated", true);
        session.setAttribute("studentId", student.getId());
        session.setAttribute("studentName", student.getFullName());

        session.setMaxInactiveInterval(30 * 60);

        return "redirect:/student/dashboard";
    }

    // STUDENT LOGOUT
    @GetMapping("/student/logout")
    public String logout(HttpSession session) {

        session.removeAttribute("studentAuthenticated");
        session.removeAttribute("studentId");
        session.removeAttribute("studentName");

        return "redirect:/student/login?logout";
    }
}

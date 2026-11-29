package com.futurepath.controller;

import com.futurepath.model.Student;
import com.futurepath.repository.StudentRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class StudentAccountPageController {

    private final StudentRepository studentRepository;

    public StudentAccountPageController(
            StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/student/profile")
    public String profile(HttpSession session, Model model) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return "redirect:/student/login";
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            session.invalidate();
            return "redirect:/student/login";
        }

        Student student = optionalStudent.get();

        model.addAttribute("student", student);
        model.addAttribute("studentName", student.getFullName());
        model.addAttribute("studentInitial",
                student.getFullName().substring(0, 1).toUpperCase());

        return "profile";
    }

    @GetMapping("/student/settings")
    public String settings(HttpSession session, Model model) {

        Long studentId = getStudentId(session);

        if (studentId == null) {
            return "redirect:/student/login";
        }

        Optional<Student> optionalStudent =
                studentRepository.findById(studentId);

        if (optionalStudent.isEmpty()) {
            session.invalidate();
            return "redirect:/student/login";
        }

        Student student = optionalStudent.get();

        model.addAttribute("student", student);
        model.addAttribute("studentName", student.getFullName());

        return "settings";
    }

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
}
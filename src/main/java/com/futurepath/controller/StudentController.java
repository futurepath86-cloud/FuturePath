
package com.futurepath.controller;

import com.futurepath.model.Student;
import com.futurepath.repository.StudentRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/admin/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public String listStudents(
            @RequestParam(required = false) String search,
            Model model) {

        List<Student> students;

        if (search != null && !search.isBlank()) {
            students =
                studentRepository
                    .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        search.trim(), search.trim()
                    );
        } else {
            students = studentRepository.findAll();
        }

        model.addAttribute("students", students);
        model.addAttribute("search", search == null ? "" : search);

        return "admin-students";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("pageTitle", "Add Student");
        return "student-form";
    }

    @PostMapping("/save")
    public String saveStudent(
            @Valid @ModelAttribute("student") Student student,
            BindingResult result,
            Model model) {

        if (studentRepository.existsByEmailIgnoreCase(student.getEmail())) {
            result.rejectValue("email", "duplicate",
                "This email address is already registered.");
        }

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Add Student");
            return "student-form";
        }

        studentRepository.save(student);

        return "redirect:/admin/students";
    }

    @GetMapping("/{id}")
    public String viewStudent(
            @PathVariable Long id,
            Model model) {

        Student student = findStudent(id);
        model.addAttribute("student", student);

        return "student-details";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        if (!List.of("ACTIVE", "SUSPENDED").contains(status)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid account status"
            );
        }

        Student student = findStudent(id);
        student.setAccountStatus(status);

        studentRepository.save(student);

        return "redirect:/admin/students/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id) {
        studentRepository.delete(findStudent(id));
        return "redirect:/admin/students";
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Student not found"
            ));
    }
}

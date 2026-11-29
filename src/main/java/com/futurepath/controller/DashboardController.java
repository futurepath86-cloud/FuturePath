
package com.futurepath.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    // STUDENT DASHBOARD
    @GetMapping("/student/dashboard")
    public String studentDashboard(HttpSession session, Model model) {

        Boolean authenticated =
                (Boolean) session.getAttribute("studentAuthenticated");

        Long studentId =
                (Long) session.getAttribute("studentId");

        String studentName =
                (String) session.getAttribute("studentName");

        // Check student authentication
        if (authenticated == null || !authenticated
                || studentId == null) {
            return "redirect:/student/login";
        }

        // Provide student information to the dashboard
        if (studentName == null || studentName.isBlank()) {
            studentName = "Student";
        }

        String studentInitial =
                studentName.trim().substring(0, 1).toUpperCase();

        model.addAttribute("studentName", studentName);
        model.addAttribute("studentInitial", studentInitial);

        return "student-dashboard";
    }

    // STUDENT JOB FINDER
    @GetMapping("/student/jobfinder")
    public String jobFinder(HttpSession session, Model model) {

        Boolean authenticated =
                (Boolean) session.getAttribute("studentAuthenticated");

        Long studentId =
                (Long) session.getAttribute("studentId");

        String studentName =
                (String) session.getAttribute("studentName");

        // Check student authentication
        if (authenticated == null || !authenticated
                || studentId == null) {
            return "redirect:/student/login";
        }

        if (studentName == null || studentName.isBlank()) {
            studentName = "Student";
        }

        model.addAttribute("studentName", studentName);

        return "jobfinder";
    }

    // ADMIN DASHBOARD
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session) {

        Boolean authenticated =
                (Boolean) session.getAttribute("adminAuthenticated");

        if (authenticated == null || !authenticated) {
            return "redirect:/admin/login";
        }

        return "admin-dashboard";
    }
}

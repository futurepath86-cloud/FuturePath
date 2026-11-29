package com.futurepath.controller;

import com.futurepath.config.AdminConfig;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
public class AdminAuthController {

    private final AdminConfig adminConfig;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthController(
            AdminConfig adminConfig,
            PasswordEncoder passwordEncoder) {

        this.adminConfig = adminConfig;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/admin/login")
    public String showLogin() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        String configuredEmail = adminConfig.getAdminEmail();
        String configuredHash = adminConfig.getAdminPasswordHash();

        if (configuredEmail == null || configuredEmail.isBlank()
                || configuredHash == null || configuredHash.isBlank()) {

            model.addAttribute(
                    "error",
                    "Administrator credentials are not configured."
            );

            return "admin-login";
        }

        boolean validEmail =
                email.trim().equalsIgnoreCase(configuredEmail.trim());

        boolean validPassword =
                passwordEncoder.matches(password, configuredHash);

        if (validEmail && validPassword) {

            session.setAttribute("adminAuthenticated", true);
            session.setAttribute("adminEmail", configuredEmail.trim());

            session.setMaxInactiveInterval(30 * 60);

            return "redirect:/admin/dashboard";
        }

        model.addAttribute(
                "error",
                "Invalid administrator email or password."
        );

        return "admin-login";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/admin/login";
    }
}
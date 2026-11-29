package com.futurepath.controller;

import com.futurepath.config.AdminConfig;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AdminAccountController {

    private final AdminConfig adminConfig;

    public AdminAccountController(AdminConfig adminConfig) {
        this.adminConfig = adminConfig;
    }

    // ADMIN PROFILE PAGE
    @GetMapping("/admin/profile")
    public String profile(HttpSession session, Model model) {

        if (!isAuthenticated(session)) {
            return "redirect:/admin/login";
        }

        String email = getAdminEmail(session);

        model.addAttribute("adminEmail", email);
        model.addAttribute("adminName", getAdminName(email));

        return "admin-profile";
    }

    // ADMIN SETTINGS PAGE
    @GetMapping("/admin/settings")
    public String settings(HttpSession session, Model model) {

        if (!isAuthenticated(session)) {
            return "redirect:/admin/login";
        }

        model.addAttribute("adminEmail", getAdminEmail(session));
        return "admin-settings";
    }

    // GET ADMIN ACCOUNT INFORMATION
    @GetMapping("/api/admin/profile")
    @ResponseBody
    public ResponseEntity<?> getProfile(HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        String email = getAdminEmail(session);

        Map<String, Object> response = new HashMap<>();
        response.put("email", email);
        response.put("name", getAdminName(email));

        return ResponseEntity.ok(response);
    }

    private boolean isAuthenticated(HttpSession session) {
        return Boolean.TRUE.equals(
                session.getAttribute("adminAuthenticated")
        );
    }

    private String getAdminEmail(HttpSession session) {
        Object email = session.getAttribute("adminEmail");

        if (email instanceof String && !((String) email).isBlank()) {
            return (String) email;
        }

        return adminConfig.getAdminEmail();
    }

    private String getAdminName(String email) {
        if (email == null || email.isBlank()) {
            return "Administrator";
        }

        String username = email.split("@")[0];
        username = username.replace(".", " ")
                           .replace("_", " ")
                           .replace("-", " ");

        String[] words = username.split("\\s+");
        StringBuilder name = new StringBuilder();

        for (String word : words) {
            if (!word.isBlank()) {
                if (name.length() > 0) {
                    name.append(" ");
                }

                name.append(
                        word.substring(0, 1).toUpperCase()
                                + word.substring(1)
                );
            }
        }

        return name.toString();
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Please log in as administrator."
                ));
    }
}
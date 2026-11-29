package com.futurepath.controller;

import com.futurepath.config.AdminConfig;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingsController {

    private final AdminConfig adminConfig;
    private final PasswordEncoder passwordEncoder;

    private final Path settingsFile = Path.of(
            System.getProperty("user.home"),
            ".futurepath-admin-settings.properties"
    );

    private final Path credentialsFile = Path.of(
            System.getProperty("user.home"),
            ".futurepath-admin.properties"
    );

    public AdminSettingsController(
            AdminConfig adminConfig,
            PasswordEncoder passwordEncoder) {

        this.adminConfig = adminConfig;
        this.passwordEncoder = passwordEncoder;
    }

    // GET ADMIN SETTINGS
    @GetMapping
    public ResponseEntity<?> getSettings(HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        Properties properties = loadSettings();

        Map<String, Object> response = new HashMap<>();

        response.put("theme",
                properties.getProperty("theme", "light"));

        response.put("accentColor",
                properties.getProperty("accentColor", "purple"));

        response.put("language",
                properties.getProperty("language", "en"));

        response.put("email", adminConfig.getAdminEmail());

        return ResponseEntity.ok(response);
    }

    // UPDATE ADMIN APPEARANCE AND LANGUAGE
    @PutMapping
    public ResponseEntity<?> updateSettings(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        String theme = request.getOrDefault("theme", "light");
        String accentColor = request.getOrDefault("accentColor", "purple");
        String language = request.getOrDefault("language", "en");

        if (!theme.equals("light") && !theme.equals("dark")) {
            return badRequest("Invalid theme.");
        }

        if (!accentColor.matches("purple|blue|green|pink|orange")) {
            return badRequest("Invalid accent color.");
        }

        if (!language.equals("en") && !language.equals("fil")) {
            return badRequest("Invalid language.");
        }

        Properties properties = loadSettings();

        properties.setProperty("theme", theme);
        properties.setProperty("accentColor", accentColor);
        properties.setProperty("language", language);

        saveProperties(settingsFile, properties);

        return ResponseEntity.ok(Map.of(
                "message", "Admin settings saved successfully.",
                "theme", theme,
                "accentColor", accentColor,
                "language", language
        ));
    }

    // CHANGE ADMIN PASSWORD
    @PutMapping("/password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");
        String confirmPassword = request.get("confirmPassword");

        if (currentPassword == null || newPassword == null
                || confirmPassword == null) {
            return badRequest("Please complete all password fields.");
        }

        if (newPassword.length() < 8) {
            return badRequest(
                    "Your new password must contain at least 8 characters."
            );
        }

        if (!newPassword.equals(confirmPassword)) {
            return badRequest("New passwords do not match.");
        }

        Properties credentials = new Properties();

        try {
            if (Files.exists(credentialsFile)) {
                try (InputStream input =
                             Files.newInputStream(credentialsFile)) {
                    credentials.load(input);
                }
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message",
                            "Unable to read administrator credentials."));
        }

        String currentHash =
                credentials.getProperty("admin.password-hash", "");

        if (currentHash.isBlank()
                || !passwordEncoder.matches(currentPassword, currentHash)) {
            return badRequest("Current password is incorrect.");
        }

        credentials.setProperty(
                "admin.password-hash",
                passwordEncoder.encode(newPassword)
        );

        if (!saveProperties(credentialsFile, credentials)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message",
                            "Unable to save the new administrator password."));
        }

        return ResponseEntity.ok(Map.of(
                "message",
                "Password updated. Restart FuturePath for the new password to take effect."
        ));
    }

    // CHECK ADMIN SESSION
    private boolean isAuthenticated(HttpSession session) {
        return Boolean.TRUE.equals(
                session.getAttribute("adminAuthenticated")
        );
    }

    // LOAD ADMIN PREFERENCES
    private Properties loadSettings() {

        Properties properties = new Properties();

        try {
            if (Files.exists(settingsFile)) {
                try (InputStream input =
                             Files.newInputStream(settingsFile)) {
                    properties.load(input);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to load administrator settings.", e
            );
        }

        return properties;
    }

    // SAVE PROPERTIES
    private boolean saveProperties(Path file, Properties properties) {

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }

            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "FuturePath Administrator Settings");
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message",
                        "Please log in as administrator."));
    }

    private ResponseEntity<?> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", message));
    }
}
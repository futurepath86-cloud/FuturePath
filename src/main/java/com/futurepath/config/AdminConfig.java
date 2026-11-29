
package com.futurepath.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminConfig {

    private final String adminEmail;
    private final String adminPasswordHash;

    public AdminConfig(@Value("${admin.email:}") String adminEmail) {
        this.adminEmail = adminEmail;

        Properties properties = new Properties();

        Path file = Path.of(
            System.getProperty("user.home"),
            ".futurepath-admin.properties"
        );

        try {
            if (Files.exists(file)) {
                try (InputStream input = Files.newInputStream(file)) {
                    properties.load(input);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                "Could not load FuturePath admin credentials.", e
            );
        }

        this.adminPasswordHash =
            properties.getProperty("admin.password-hash", "");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public String getAdminPasswordHash() {
        return adminPasswordHash;
    }
}

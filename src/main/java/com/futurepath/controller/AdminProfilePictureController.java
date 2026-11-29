package com.futurepath.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/profile/picture")
public class AdminProfilePictureController {

    private final Path pictureDirectory = Path.of(
            System.getProperty("user.home"),
            ".futurepath-admin-profile"
    );

    private final Path pngFile = pictureDirectory.resolve("profile.png");
    private final Path jpgFile = pictureDirectory.resolve("profile.jpg");

    // UPLOAD OR REPLACE PROFILE PICTURE
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPicture(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        if (file == null || file.isEmpty()) {
            return badRequest("Please select an image.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            return badRequest("Image must be 5 MB or smaller.");
        }

        String contentType = file.getContentType();

        String extension;

        if (MediaType.IMAGE_PNG_VALUE.equalsIgnoreCase(contentType)) {
            extension = ".png";
        } else if (MediaType.IMAGE_JPEG_VALUE.equalsIgnoreCase(contentType)) {
            extension = ".jpg";
        } else {
            return badRequest("Only PNG and JPG images are supported.");
        }

        try {
            BufferedImage image = ImageIO.read(file.getInputStream());

            if (image == null) {
                return badRequest("The selected file is not a valid image.");
            }

            Files.createDirectories(pictureDirectory);

            Path destination = extension.equals(".png")
                    ? pngFile
                    : jpgFile;

            Path previousFile = extension.equals(".png")
                    ? jpgFile
                    : pngFile;

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            Files.deleteIfExists(previousFile);

            return ResponseEntity.ok(Map.of(
                    "message", "Profile picture uploaded successfully.",
                    "pictureUrl", "/api/admin/profile/picture"
            ));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message", "Unable to save profile picture."
                    ));
        }
    }

    // DISPLAY SAVED PROFILE PICTURE
    @GetMapping
    public ResponseEntity<?> getPicture(HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        try {
            Path imageFile;
            MediaType mediaType;

            if (Files.exists(pngFile)) {
                imageFile = pngFile;
                mediaType = MediaType.IMAGE_PNG;
            } else if (Files.exists(jpgFile)) {
                imageFile = jpgFile;
                mediaType = MediaType.IMAGE_JPEG;
            } else {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = Files.readAllBytes(imageFile);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .cacheControl(CacheControl.noStore())
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"admin-profile-picture\""
                    )
                    .body(imageBytes);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // DELETE SAVED PROFILE PICTURE
    @DeleteMapping
    public ResponseEntity<?> deletePicture(HttpSession session) {

        if (!isAuthenticated(session)) {
            return unauthorized();
        }

        try {
            Files.deleteIfExists(pngFile);
            Files.deleteIfExists(jpgFile);

            return ResponseEntity.ok(Map.of(
                    "message", "Profile picture removed successfully."
            ));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message", "Unable to remove profile picture."
                    ));
        }
    }

    private boolean isAuthenticated(HttpSession session) {
        return Boolean.TRUE.equals(
                session.getAttribute("adminAuthenticated")
        );
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message", "Please log in as administrator."
                ));
    }

    private ResponseEntity<?> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", message));
    }
}
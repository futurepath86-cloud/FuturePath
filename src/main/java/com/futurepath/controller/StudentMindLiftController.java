
package com.futurepath.controller;

import com.futurepath.model.ContentItem;
import com.futurepath.repository.ContentItemRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/student/mindlift")
public class StudentMindLiftController {

    private final ContentItemRepository contentRepository;

    private static final List<String> MINDLIFT_SUBCATEGORIES = List.of(
            "Feeling Drained",
            "Feeling Overwhelmed",
            "Losing Motivation",
            "Academic Pressure",
            "Uncertain About the Future",
            "Words of Encouragement",
            "Bible Verses"
    );

    public StudentMindLiftController(
            ContentItemRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    @GetMapping
    public String showMindLift(
            @RequestParam(required = false) String category,
            HttpSession session,
            Model model) {

        // STUDENT INFORMATION
        String studentName =
                (String) session.getAttribute("studentName");

        if (studentName == null || studentName.isBlank()) {
            studentName = "Student";
        }

        String studentInitial =
                studentName.trim().substring(0, 1).toUpperCase();

        model.addAttribute("studentName", studentName);
        model.addAttribute("studentInitial", studentInitial);

        // VALIDATE SELECTED CATEGORY
        String selectedCategory = null;

        if (category != null
                && MINDLIFT_SUBCATEGORIES.contains(category)) {
            selectedCategory = category;
        }

        // RETRIEVE PUBLISHED MESSAGES
        List<ContentItem> messages;

        if (selectedCategory != null) {

            messages = contentRepository
                    .findByCategoryIgnoreCaseAndSubcategoryIgnoreCaseAndStatusIgnoreCase(
                            "MINDLIFT",
                            selectedCategory,
                            "PUBLISHED"
                    );

        } else {

            messages = contentRepository
                    .findByCategoryIgnoreCaseAndStatusIgnoreCase(
                            "MINDLIFT",
                            "PUBLISHED"
                    );
        }

        // PAGE INFORMATION
        model.addAttribute("messages", messages);
        model.addAttribute("totalMessages", messages.size());

        model.addAttribute(
                "mindliftCategories",
                MINDLIFT_SUBCATEGORIES
        );

        model.addAttribute(
                "selectedCategory",
                selectedCategory
        );

        return "mindlift";
    }
}

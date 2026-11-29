
package com.futurepath.controller;

import com.futurepath.model.ContentItem;
import com.futurepath.repository.ContentItemRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/content")
public class AdminContentController {

    private final ContentItemRepository contentRepository;

    private static final List<String> CATEGORIES = List.of(
            "MINDLIFT",
            "COURSE",
            "COLLEGE",
            "JOB"
    );

    private static final List<String> MINDLIFT_SUBCATEGORIES = List.of(
            "Feeling Drained",
            "Feeling Overwhelmed",
            "Losing Motivation",
            "Academic Pressure",
            "Uncertain About the Future",
            "Words of Encouragement",
            "Bible Verses"
    );

    public AdminContentController(
            ContentItemRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    // DISPLAY CONTENT MANAGEMENT PAGE
    @GetMapping
    public String showContent(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            Model model) {

        List<ContentItem> items;

        if (category != null && !category.isBlank()
                && status != null && !status.isBlank()) {

            items = contentRepository
                    .findByCategoryIgnoreCaseAndStatusIgnoreCase(
                            category, status);

        } else if (category != null && !category.isBlank()) {

            items = contentRepository
                    .findByCategoryIgnoreCase(category);

        } else if (status != null && !status.isBlank()) {

            items = contentRepository
                    .findByStatusIgnoreCase(status);

        } else {

            items = contentRepository.findAll();
        }

        addPageAttributes(model);

        model.addAttribute("items", items);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedStatus", status);

        return "admin-content";
    }

    // SAVE NEW OR UPDATED CONTENT
    @PostMapping("/save")
    public String saveContent(
            @RequestParam(required = false) Long id,
            @RequestParam String category,
            @RequestParam(required = false) String subcategory,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String sourceUrl,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String applicationUrl,
            RedirectAttributes redirectAttributes) {

        if (category == null
                || !CATEGORIES.contains(category.toUpperCase())
                || title == null
                || title.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Please provide a valid category and content title."
            );

            return "redirect:/admin/content";
        }

        category = category.toUpperCase();

        if ("MINDLIFT".equals(category)) {

            if (subcategory == null
                    || !MINDLIFT_SUBCATEGORIES.contains(subcategory)) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Please select a valid MindLift subcategory."
                );

                return "redirect:/admin/content";
            }

        } else {
            subcategory = null;
        }

        ContentItem item;

        if (id == null) {
            item = new ContentItem();
        } else {
            item = contentRepository.findById(id).orElse(null);

            if (item == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "The content item could not be found."
                );

                return "redirect:/admin/content";
            }
        }

        item.setCategory(category);
        item.setSubcategory(subcategory);
        item.setTitle(title.trim());
        item.setDescription(description);
        item.setContent(content);
        item.setSourceUrl(sourceUrl);
        item.setLocation(location);
        item.setApplicationUrl(applicationUrl);

        if (item.getStatus() == null
                || item.getStatus().isBlank()) {
            item.setStatus("DRAFT");
        }

        contentRepository.save(item);

        redirectAttributes.addFlashAttribute(
                "success",
                "Content saved successfully."
        );

        return "redirect:/admin/content";
    }

    // EDIT CONTENT
    @GetMapping("/edit/{id}")
    public String editContent(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        ContentItem item =
                contentRepository.findById(id).orElse(null);

        if (item == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Content item not found."
            );

            return "redirect:/admin/content";
        }

        addPageAttributes(model);

        model.addAttribute("editItem", item);
        model.addAttribute("items", contentRepository.findAll());

        return "admin-content";
    }

    // PUBLISH CONTENT
    @PostMapping("/{id}/publish")
    public String publishContent(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        ContentItem item =
                contentRepository.findById(id).orElse(null);

        if (item == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Content item not found."
            );

        } else {

            item.setStatus("PUBLISHED");
            contentRepository.save(item);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Content published successfully."
            );
        }

        return "redirect:/admin/content";
    }

    // ARCHIVE CONTENT
    @PostMapping("/{id}/archive")
    public String archiveContent(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        ContentItem item =
                contentRepository.findById(id).orElse(null);

        if (item == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Content item not found."
            );

        } else {

            item.setStatus("ARCHIVED");
            contentRepository.save(item);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Content archived successfully."
            );
        }

        return "redirect:/admin/content";
    }

    // DELETE CONTENT
    @PostMapping("/{id}/delete")
    public String deleteContent(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (!contentRepository.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Content item not found."
            );

        } else {

            contentRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Content deleted successfully."
            );
        }

        return "redirect:/admin/content";
    }

    // COMMON PAGE ATTRIBUTES
    private void addPageAttributes(Model model) {

        model.addAttribute("categories", CATEGORIES);

        model.addAttribute(
                "mindliftSubcategories",
                MINDLIFT_SUBCATEGORIES
        );

        model.addAttribute(
                "totalContent",
                contentRepository.count()
        );

        model.addAttribute(
                "draftCount",
                contentRepository.countByStatusIgnoreCase("DRAFT")
        );

        model.addAttribute(
                "publishedCount",
                contentRepository.countByStatusIgnoreCase("PUBLISHED")
        );

        model.addAttribute(
                "archivedCount",
                contentRepository.countByStatusIgnoreCase("ARCHIVED")
        );
    }
}

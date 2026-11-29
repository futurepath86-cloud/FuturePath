
package com.futurepath.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "content_items")
public class ContentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MAIN CONTENT CATEGORY
    @Column(nullable = false, length = 50)
    private String category;

    // MINDLIFT SUBCATEGORY
    @Column(length = 100)
    private String subcategory;

    // CONTENT INFORMATION
    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String content;

    // EXTERNAL LINKS
    @Column(length = 500)
    private String sourceUrl;

    @Column(length = 500)
    private String location;

    @Column(length = 500)
    private String applicationUrl;

    // PUBLICATION STATUS
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    // TIMESTAMPS
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ContentItem() {
    }

    // AUTOMATICALLY SET TIMESTAMPS
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null || status.isBlank()) {
            status = "DRAFT";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ID
    public Long getId() {
        return id;
    }

    // MAIN CATEGORY
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // SUBCATEGORY
    public String getSubcategory() {
        return subcategory;
    }

    public void setSubcategory(String subcategory) {
        this.subcategory = subcategory;
    }

    // TITLE
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // DESCRIPTION
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // MAIN CONTENT
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    // SOURCE URL
    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    // LOCATION
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    // APPLICATION URL
    public String getApplicationUrl() {
        return applicationUrl;
    }

    public void setApplicationUrl(String applicationUrl) {
        this.applicationUrl = applicationUrl;
    }

    // STATUS
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // CREATED DATE
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // UPDATED DATE
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

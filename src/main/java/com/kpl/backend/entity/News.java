package com.kpl.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class News {
    private Integer id;
    private String title;
    private String content;
    private String summary;
    private String author;
    private String category;
    private String tags;
    private String cover;
    private Boolean hasVideo = false;
    private Integer views = 0;
    private Boolean isFeatured = false;
    private String status = "published";
    private String gradient;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

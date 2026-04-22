package com.kpl.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Integer id;
    private Post post;
    private User user;
    private String content;
    private LocalDateTime createdAt = LocalDateTime.now();
}

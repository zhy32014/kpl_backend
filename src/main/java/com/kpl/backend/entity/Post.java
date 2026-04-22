package com.kpl.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Post {
    private Integer id;
    private User user;
    private String content;
    private String images;
    private Integer likes = 0;
    private Integer comments = 0;
    private String topic;
    private LocalDateTime createdAt = LocalDateTime.now();
    private List<Comment> commentList = new ArrayList<>();
}

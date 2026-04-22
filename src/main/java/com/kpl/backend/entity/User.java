package com.kpl.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String email;
    private String nickname;
    private String avatar;
    private String role = "USER";
    private Boolean enabled = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

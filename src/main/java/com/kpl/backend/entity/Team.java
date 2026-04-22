package com.kpl.backend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Team {
    private Integer id;

    private String name;

    private String fullName;

    private String shortName;

    private String city;
    private String stadium;
    private String logo;
    private String color;

    private String secondaryColor;

    private Integer foundedYear;

    private String coach;

    private Boolean isChampion = false;

    private String championship;

    private String groupName;

    private Integer springRank;

    private Integer wins = 0;
    private Integer losses = 0;

    private BigDecimal winRate = BigDecimal.ZERO;

    private Integer points = 0;

    private String description;

    private List<Player> roster = new ArrayList<>();

    private List<TeamAchievement> achievements = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

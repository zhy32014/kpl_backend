package com.kpl.backend.entity;

import lombok.Data;

@Data
public class TeamAchievement {
    private Integer id;
    private Team team;
    private String achievement;
}

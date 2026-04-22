package com.kpl.backend.entity;

import lombok.Data;

@Data
public class PlayerHero {
    private Integer id;
    private Player player;
    private String heroName;
}

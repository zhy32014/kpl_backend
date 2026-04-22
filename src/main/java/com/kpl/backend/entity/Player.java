package com.kpl.backend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class Player {
    private Integer id;

    private Team team;

    private String name;

    private String realName;

    private String position;
    private String role;
    private String avatar;

    private String birthDate;

    private String nativePlace;

    private String boardingTime;

    private Integer positionCode;

    private BigDecimal winCr;

    private Integer kdaRank;

    private Integer dmgMin;

    private Integer dmgMinRank;

    private Integer teamDmgMin;

    private Integer teamDmgMinRank;

    private String signatureHero;

    private BigDecimal kd = BigDecimal.ZERO;

    private Integer mvpCount = 0;

    private Integer gamesPlayed = 0;

    private Boolean isStarter = true;

    private Boolean isFmvp = false;

    private String fmvpTournament;

    private List<PlayerHero> heroPool = new ArrayList<>();
}

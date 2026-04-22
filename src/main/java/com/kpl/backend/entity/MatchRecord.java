package com.kpl.backend.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MatchRecord {
    private String id;

    private String tournament;

    private String stage;

    private LocalDate matchDate;

    private String matchTime;

    private String venue;

    private String status = "upcoming";

    private String teamAId;

    private String teamAName;

    private Integer teamAScore = 0;

    private String teamALogo;

    private String teamBId;

    private String teamBName;

    private Integer teamBScore = 0;

    private String teamBLogo;

    private String replayUrl;

    private String result;
    private String format;
    private String note;

    private LocalDateTime createdAt = LocalDateTime.now();
}

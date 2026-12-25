package com.fms.model;

import java.time.LocalDate;

public class Match {
    private final int matchId;
    private final int homeTeamId;
    private final int awayTeamId;
    private final LocalDate matchDate;
    private final String homeTeamName;
    private final String awayTeamName;
    private final Integer homeGoals;
    private final Integer awayGoals;
    private final String status;

    public Match(int homeTeamId, int awayTeamId, LocalDate matchDate) {
        this(0, homeTeamId, awayTeamId, matchDate, null, null, null, null, "SCHEDULED");
    }

    public Match(int matchId, int homeTeamId, int awayTeamId, LocalDate matchDate,
                 String homeTeamName, String awayTeamName, Integer homeGoals, Integer awayGoals,
                 String status) {
        this.matchId = matchId;
        this.homeTeamId = homeTeamId;
        this.awayTeamId = awayTeamId;
        this.matchDate = matchDate;
        this.homeTeamName = homeTeamName;
        this.awayTeamName = awayTeamName;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.status = status;
    }

    public int getMatchId() { return matchId; }
    public int getHomeTeamId() { return homeTeamId; }
    public int getAwayTeamId() { return awayTeamId; }
    public LocalDate getMatchDate() { return matchDate; }
    public String getHomeTeamName() { return homeTeamName; }
    public String getAwayTeamName() { return awayTeamName; }
    public Integer getHomeGoals() { return homeGoals; }
    public Integer getAwayGoals() { return awayGoals; }
    public String getStatus() { return status; }
}

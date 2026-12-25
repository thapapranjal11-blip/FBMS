package com.fms.model;

public class PlayerStatistic {
    private final String playerName;
    private final int matchesPlayed;
    private final int goals;
    private final int assists;
    private final int yellowCards;
    private final int redCards;

    public PlayerStatistic(String playerName, int matchesPlayed, int goals, int assists,
                           int yellowCards, int redCards) {
        this.playerName = playerName;
        this.matchesPlayed = matchesPlayed;
        this.goals = goals;
        this.assists = assists;
        this.yellowCards = yellowCards;
        this.redCards = redCards;
    }

    public String getPlayerName() { return playerName; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public int getGoals() { return goals; }
    public int getAssists() { return assists; }
    public int getYellowCards() { return yellowCards; }
    public int getRedCards() { return redCards; }
}

package com.fms.model;

public class Team {
    private final int teamId;
    private final String teamName;
    private final String city;

    public Team(String teamName, String city) {
        this(0, teamName, city);
    }

    public Team(int teamId, String teamName, String city) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.city = city;
    }

    public int getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public String getCity() { return city; }
}

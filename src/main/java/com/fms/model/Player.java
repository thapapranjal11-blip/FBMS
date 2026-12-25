package com.fms.model;

import java.time.LocalDate;

public class Player {
    private int playerId;
    private String name;
    private int age;
    private String position;
    private int jerseyNo;
    private int teamId;
    private String teamName;
    private boolean banned;
    private LocalDate bannedUntil;

    public Player(String name, int age, String position, int jerseyNo, int teamId) {
        this.name = name;
        this.age = age;
        this.position = position;
        this.jerseyNo = jerseyNo;
        this.teamId = teamId;
    }

    public Player(int playerId, String name, int age, String position, int jerseyNo, int teamId,
                  String teamName, boolean banned) {
        this(playerId, name, age, position, jerseyNo, teamId, teamName, banned, null);
    }

    public Player(int playerId, String name, int age, String position, int jerseyNo, int teamId,
                  String teamName, boolean banned, LocalDate bannedUntil) {
        this(name, age, position, jerseyNo, teamId);
        this.playerId = playerId;
        this.teamName = teamName;
        this.banned = banned;
        this.bannedUntil = bannedUntil;
    }

    public int getPlayerId() { return playerId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPosition() { return position; }
    public int getJerseyNo() { return jerseyNo; }
    public int getTeamId() { return teamId; }
    public String getTeamName() { return teamName; }
    public boolean isBanned() { return banned; }
    public LocalDate getBannedUntil() { return bannedUntil; }
}

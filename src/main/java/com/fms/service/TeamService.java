package com.fms.service;

import com.fms.dao.TeamDAO;
import com.fms.model.Team;

import java.sql.SQLException;
import java.util.List;

public class TeamService {
    private final TeamDAO teamDAO = new TeamDAO();

    public void addTeam(String teamName, String city) throws SQLException {
        teamDAO.add(new Team(InputValidator.requiredText("Team name", teamName, 100),
                InputValidator.requiredText("City", city, 100)));
    }

    public List<Team> getAllTeams() throws SQLException { return teamDAO.findAll(); }

    public List<Team> searchTeams(String keyword) throws SQLException {
        return teamDAO.search(keyword == null ? "" : keyword.trim());
    }

    public boolean deleteTeam(int teamId) throws SQLException {
        InputValidator.positiveId("Team ID", teamId);
        return teamDAO.delete(teamId);
    }
}

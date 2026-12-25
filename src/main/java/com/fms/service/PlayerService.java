package com.fms.service;

import com.fms.dao.PlayerDAO;
import com.fms.dao.TeamDAO;
import com.fms.model.Player;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PlayerService {
    private final PlayerDAO playerDAO = new PlayerDAO();
    private final TeamDAO teamDAO = new TeamDAO();

    public void addPlayer(String name, int age, String position, int jerseyNo, int teamId)
            throws SQLException {
        InputValidator.player(name, age, position, jerseyNo, teamId);
        if (!teamDAO.existsAnyTeam()) {
            throw new IllegalStateException("No teams available. Please create a team before adding players.");
        }
        if (!teamDAO.existsById(teamId)) throw new IllegalArgumentException("Team ID does not exist.");
        playerDAO.add(new Player(name.trim(), age, position.trim(), jerseyNo, teamId));
    }

    public List<Player> getAllPlayers() throws SQLException { return playerDAO.findAll(); }

    public List<Player> getPlayersByTeam(int teamId) throws SQLException {
        InputValidator.positiveId("Team ID", teamId);
        if (!teamDAO.existsById(teamId)) throw new IllegalArgumentException("Team ID does not exist.");
        return playerDAO.findByTeamId(teamId);
    }

    public List<Player> searchPlayers(String keyword) throws SQLException {
        return playerDAO.search(keyword == null ? "" : keyword.trim());
    }

    public boolean updatePlayer(int playerId, String name, int age, String position,
                                int jerseyNo, int teamId) throws SQLException {
        InputValidator.positiveId("Player ID", playerId);
        InputValidator.player(name, age, position, jerseyNo, teamId);
        if (!teamDAO.existsById(teamId)) throw new IllegalArgumentException("Team ID does not exist.");
        return playerDAO.update(new Player(playerId, name.trim(), age, position.trim(), jerseyNo, teamId, null, false));
    }

    public boolean deletePlayer(int playerId) throws SQLException {
        InputValidator.positiveId("Player ID", playerId);
        return playerDAO.delete(playerId);
    }

    public boolean banPlayer(int playerId, int days) throws SQLException {
        InputValidator.positiveId("Player ID", playerId);
        if (days < 1 || days > 3650) {
            throw new IllegalArgumentException("Ban duration must be between 1 and 3650 days.");
        }
        return playerDAO.ban(playerId, LocalDate.now().plusDays(days));
    }

    public boolean unbanPlayer(int playerId) throws SQLException {
        InputValidator.positiveId("Player ID", playerId);
        return playerDAO.unban(playerId);
    }
}

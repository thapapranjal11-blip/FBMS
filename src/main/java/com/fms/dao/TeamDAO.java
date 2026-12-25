package com.fms.dao;

import com.fms.database.DatabaseConnection;
import com.fms.model.Team;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {
    public void add(Team team) throws SQLException {
        String sql = "INSERT INTO teams (team_name, city) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, team.getTeamName());
            statement.setString(2, team.getCity());
            statement.executeUpdate();
        }
    }

    public List<Team> findAll() throws SQLException {
        return findBy("SELECT team_id, team_name, city FROM teams ORDER BY team_id", null);
    }

    public List<Team> search(String keyword) throws SQLException {
        String sql = "SELECT team_id, team_name, city FROM teams "
                + "WHERE team_name LIKE ? OR city LIKE ? ORDER BY team_id";
        String searchTerm = "%" + keyword + "%";
        return findBy(sql, searchTerm);
    }

    public boolean existsAnyTeam() throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM teams)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            results.next();
            return results.getBoolean(1);
        }
    }

    public boolean existsById(int teamId) throws SQLException {
        String sql = "SELECT 1 FROM teams WHERE team_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, teamId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    public boolean delete(int teamId) throws SQLException {
        String sql = "DELETE FROM teams WHERE team_id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM players WHERE team_id = ?) "
                + "AND NOT EXISTS (SELECT 1 FROM matches WHERE home_team_id = ? OR away_team_id = ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, teamId);
            statement.setInt(2, teamId);
            statement.setInt(3, teamId);
            statement.setInt(4, teamId);
            return statement.executeUpdate() > 0;
        }
    }

    private List<Team> findBy(String sql, String searchTerm) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (searchTerm != null) {
                statement.setString(1, searchTerm);
                statement.setString(2, searchTerm);
            }
            List<Team> teams = new ArrayList<>();
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    teams.add(new Team(results.getInt("team_id"),
                            results.getString("team_name"), results.getString("city")));
                }
            }
            return teams;
        }
    }
}

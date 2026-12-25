package com.fms.dao;

import com.fms.database.DatabaseConnection;
import com.fms.model.Match;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {
    private static final String SELECT_BASE = """
            SELECT m.match_id, m.home_team_id, m.away_team_id, m.match_date,
                   home.team_name AS home_team_name, away.team_name AS away_team_name,
                   r.home_goals, r.away_goals, m.status
            FROM matches m
            JOIN teams home ON home.team_id = m.home_team_id
            JOIN teams away ON away.team_id = m.away_team_id
            LEFT JOIN match_results r ON r.match_id = m.match_id
            """;

    public void schedule(Match match) throws SQLException {
        String sql = "INSERT INTO matches (home_team_id, away_team_id, match_date) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, match.getHomeTeamId());
            statement.setInt(2, match.getAwayTeamId());
            statement.setDate(3, Date.valueOf(match.getMatchDate()));
            statement.executeUpdate();
        }
    }

    public List<Match> findAll() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BASE + " ORDER BY m.match_date, m.match_id");
             ResultSet results = statement.executeQuery()) {
            List<Match> matches = new ArrayList<>();
            while (results.next()) {
                matches.add(readMatch(results));
            }
            return matches;
        }
    }

    public void recordResult(int matchId, int homeGoals, int awayGoals) throws SQLException {
        String sql = "INSERT INTO match_results (match_id, home_goals, away_goals) VALUES (?, ?, ?)";
        String statusSql = "UPDATE matches SET status = 'FINISHED' WHERE match_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement resultStatement = connection.prepareStatement(sql);
             PreparedStatement statusStatement = connection.prepareStatement(statusSql)) {
            connection.setAutoCommit(false);
            try {
                resultStatement.setInt(1, matchId);
                resultStatement.setInt(2, homeGoals);
                resultStatement.setInt(3, awayGoals);
                resultStatement.executeUpdate();

                statusStatement.setInt(1, matchId);
                statusStatement.executeUpdate();
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public String findStatus(int matchId) throws SQLException {
        String sql = "SELECT status FROM matches WHERE match_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matchId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? results.getString("status") : null;
            }
        }
    }

    public boolean hasResult(int matchId) throws SQLException {
        String sql = "SELECT 1 FROM match_results WHERE match_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matchId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    public boolean hasPerformance(int matchId, int playerId) throws SQLException {
        String sql = "SELECT 1 FROM player_performance WHERE match_id = ? AND player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matchId);
            statement.setInt(2, playerId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    public boolean cancel(int matchId) throws SQLException {
        String sql = "UPDATE matches SET status = 'CANCELLED' "
                + "WHERE match_id = ? AND status = 'SCHEDULED' "
                + "AND NOT EXISTS (SELECT 1 FROM match_results WHERE match_id = ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matchId);
            statement.setInt(2, matchId);
            return statement.executeUpdate() > 0;
        }
    }

    public void recordPerformance(int matchId, int playerId, int goals, int assists,
                                  int yellowCards, int redCards) throws SQLException {
        String sql = "INSERT INTO player_performance "
                + "(match_id, player_id, goals, assists, yellow_cards, red_cards) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matchId);
            statement.setInt(2, playerId);
            statement.setInt(3, goals);
            statement.setInt(4, assists);
            statement.setInt(5, yellowCards);
            statement.setInt(6, redCards);
            statement.executeUpdate();
        }
    }

    private Match readMatch(ResultSet results) throws SQLException {
        Integer homeGoals = results.getObject("home_goals", Integer.class);
        Integer awayGoals = results.getObject("away_goals", Integer.class);
        LocalDate date = results.getDate("match_date").toLocalDate();
        return new Match(results.getInt("match_id"), results.getInt("home_team_id"),
                results.getInt("away_team_id"), date, results.getString("home_team_name"),
                results.getString("away_team_name"), homeGoals, awayGoals, results.getString("status"));
    }
}

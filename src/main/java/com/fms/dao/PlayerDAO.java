package com.fms.dao;

import com.fms.database.DatabaseConnection;
import com.fms.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {
    private static final String SELECT_BASE = """
            SELECT p.player_id, p.name, p.age, p.position, p.jersey_no,
                   p.team_id, t.team_name,
                   CASE WHEN p.banned = TRUE
                             AND (p.banned_until IS NULL OR p.banned_until >= CURRENT_DATE)
                        THEN TRUE ELSE FALSE END AS banned,
                   p.banned_until
            FROM players p
            JOIN teams t ON t.team_id = p.team_id
            """;

    public void add(Player player) throws SQLException {
        String sql = "INSERT INTO players (name, age, position, jersey_no, team_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, player.getName());
            statement.setInt(2, player.getAge());
            statement.setString(3, player.getPosition());
            statement.setInt(4, player.getJerseyNo());
            statement.setInt(5, player.getTeamId());
            statement.executeUpdate();
        }
    }

    public List<Player> findAll() throws SQLException {
        return query(SELECT_BASE + " ORDER BY p.player_id");
    }

    public List<Player> findByTeamId(int teamId) throws SQLException {
        return query(SELECT_BASE + " WHERE p.team_id = " + teamId + " ORDER BY p.player_id");
    }

    public List<Player> search(String keyword) throws SQLException {
        String sql = SELECT_BASE + " WHERE p.name LIKE ? OR p.position LIKE ? OR t.team_name LIKE ? ORDER BY p.player_id";
        String searchTerm = "%" + keyword + "%";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, searchTerm);
            statement.setString(2, searchTerm);
            statement.setString(3, searchTerm);
            return readPlayers(statement);
        }
    }

    public boolean update(Player player) throws SQLException {
        String sql = "UPDATE players SET name = ?, age = ?, position = ?, jersey_no = ?, team_id = ? WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, player.getName());
            statement.setInt(2, player.getAge());
            statement.setString(3, player.getPosition());
            statement.setInt(4, player.getJerseyNo());
            statement.setInt(5, player.getTeamId());
            statement.setInt(6, player.getPlayerId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int playerId) throws SQLException {
        String sql = "DELETE FROM players WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean ban(int playerId, LocalDate bannedUntil) throws SQLException {
        String sql = "UPDATE players SET banned = TRUE, banned_until = ? WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(bannedUntil));
            statement.setInt(2, playerId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean unban(int playerId) throws SQLException {
        String sql = "UPDATE players SET banned = FALSE, banned_until = NULL WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean isBanned(int playerId) throws SQLException {
        String sql = "SELECT 1 FROM players WHERE player_id = ? AND banned = TRUE "
                + "AND (banned_until IS NULL OR banned_until >= CURRENT_DATE)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    public boolean existsById(int playerId) throws SQLException {
        String sql = "SELECT 1 FROM players WHERE player_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playerId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    private List<Player> query(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            return readPlayers(statement);
        }
    }

    private List<Player> readPlayers(PreparedStatement statement) throws SQLException {
        List<Player> players = new ArrayList<>();
        try (ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                players.add(new Player(results.getInt("player_id"), results.getString("name"),
                        results.getInt("age"), results.getString("position"),
                        results.getInt("jersey_no"), results.getInt("team_id"),
                        results.getString("team_name"), results.getBoolean("banned"),
                        results.getDate("banned_until") == null
                                ? null : results.getDate("banned_until").toLocalDate()));
            }
        }
        return players;
    }
}

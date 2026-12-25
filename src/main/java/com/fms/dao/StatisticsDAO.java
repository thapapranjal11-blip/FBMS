package com.fms.dao;

import com.fms.database.DatabaseConnection;
import com.fms.model.PlayerStatistic;
import com.fms.model.TeamStanding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatisticsDAO {
    public List<TeamStanding> getTeamStandings() throws SQLException {
        String sql = "SELECT t.team_name, COALESCE(s.played, 0) played, COALESCE(s.wins, 0) wins, "
                + "COALESCE(s.draws, 0) draws, COALESCE(s.losses, 0) losses, COALESCE(s.goals_for, 0) goals_for, "
                + "COALESCE(s.goals_against, 0) goals_against, COALESCE(s.points, 0) points "
                + "FROM teams t LEFT JOIN team_statistics s ON s.team_id = t.team_id "
                + "ORDER BY points DESC, "
                + "(CAST(COALESCE(s.goals_for, 0) AS SIGNED) - "
                + "CAST(COALESCE(s.goals_against, 0) AS SIGNED)) DESC, t.team_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<TeamStanding> standings = new ArrayList<>();
            while (results.next()) {
                standings.add(new TeamStanding(results.getString("team_name"), results.getInt("played"),
                        results.getInt("wins"), results.getInt("draws"), results.getInt("losses"),
                        results.getInt("goals_for"), results.getInt("goals_against"), results.getInt("points")));
            }
            return standings;
        }
    }

    public List<PlayerStatistic> getPlayerStatistics() throws SQLException {
        String sql = "SELECT p.name, COALESCE(s.matches_played, 0) matches_played, COALESCE(s.goals, 0) goals, "
                + "COALESCE(s.assists, 0) assists, COALESCE(s.yellow_cards, 0) yellow_cards, "
                + "COALESCE(s.red_cards, 0) red_cards FROM players p "
                + "LEFT JOIN player_statistics s ON s.player_id = p.player_id "
                + "ORDER BY goals DESC, assists DESC, p.name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<PlayerStatistic> statistics = new ArrayList<>();
            while (results.next()) {
                statistics.add(new PlayerStatistic(results.getString("name"), results.getInt("matches_played"),
                        results.getInt("goals"), results.getInt("assists"), results.getInt("yellow_cards"),
                        results.getInt("red_cards")));
            }
            return statistics;
        }
    }
}

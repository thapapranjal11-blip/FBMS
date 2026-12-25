package com.fms.service;

import com.fms.dao.MatchDAO;
import com.fms.dao.PlayerDAO;
import com.fms.dao.TeamDAO;
import com.fms.model.Match;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MatchService {
    private final MatchDAO matchDAO = new MatchDAO();
    private final PlayerDAO playerDAO = new PlayerDAO();
    private final TeamDAO teamDAO = new TeamDAO();

    public void schedule(int homeTeamId, int awayTeamId, LocalDate date) throws SQLException {
        InputValidator.match(homeTeamId, awayTeamId, date);
        if (!teamDAO.existsById(homeTeamId) || !teamDAO.existsById(awayTeamId)) {
            throw new IllegalArgumentException("Both team IDs must exist.");
        }
        matchDAO.schedule(new Match(homeTeamId, awayTeamId, date));
    }

    public List<Match> getAllMatches() throws SQLException { return matchDAO.findAll(); }

    public void recordResult(int matchId, int homeGoals, int awayGoals) throws SQLException {
        InputValidator.positiveId("Match ID", matchId);
        InputValidator.nonNegative("Home goals", homeGoals);
        InputValidator.nonNegative("Away goals", awayGoals);
        String status = matchDAO.findStatus(matchId);
        if (status == null) throw new IllegalArgumentException("Match ID does not exist.");
        if (!"SCHEDULED".equalsIgnoreCase(status)) throw new IllegalArgumentException("Only scheduled matches can receive results.");
        if (matchDAO.hasResult(matchId)) throw new IllegalArgumentException("This match already has a result.");
        matchDAO.recordResult(matchId, homeGoals, awayGoals);
    }

    public boolean cancelMatch(int matchId) throws SQLException {
        InputValidator.positiveId("Match ID", matchId);
        return matchDAO.cancel(matchId);
    }

    public void recordPerformance(int matchId, int playerId, int goals, int assists,
                                  int yellowCards, int redCards) throws SQLException {
        InputValidator.positiveId("Match ID", matchId);
        InputValidator.positiveId("Player ID", playerId);
        InputValidator.nonNegative("Goals", goals);
        InputValidator.nonNegative("Assists", assists);
        InputValidator.nonNegative("Yellow cards", yellowCards);
        InputValidator.nonNegative("Red cards", redCards);
        String status = matchDAO.findStatus(matchId);
        if (status == null) throw new IllegalArgumentException("Match ID does not exist.");
        if ("CANCELLED".equalsIgnoreCase(status)) throw new IllegalArgumentException("Cancelled matches cannot receive performance records.");
        if (!playerDAO.existsById(playerId)) throw new IllegalArgumentException("Player ID does not exist.");
        if (playerDAO.isBanned(playerId)) throw new IllegalArgumentException("Banned players cannot receive performance records.");
        if (matchDAO.hasPerformance(matchId, playerId)) throw new IllegalArgumentException("Performance is already recorded for this player and match.");
        matchDAO.recordPerformance(matchId, playerId, goals, assists, yellowCards, redCards);
    }
}

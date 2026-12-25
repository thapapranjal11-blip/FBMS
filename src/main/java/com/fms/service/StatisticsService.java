package com.fms.service;

import com.fms.dao.StatisticsDAO;
import com.fms.model.PlayerStatistic;
import com.fms.model.TeamStanding;

import java.sql.SQLException;
import java.util.List;

public class StatisticsService {
    private final StatisticsDAO statisticsDAO = new StatisticsDAO();

    public List<TeamStanding> getTeamStandings() throws SQLException { return statisticsDAO.getTeamStandings(); }
    public List<PlayerStatistic> getPlayerStatistics() throws SQLException { return statisticsDAO.getPlayerStatistics(); }
}

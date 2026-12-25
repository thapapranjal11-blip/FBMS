package com.fms.web;

import com.fms.model.PlayerStatistic;
import com.fms.model.TeamStanding;
import com.fms.service.StatisticsService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

public class StatisticsServlet extends HttpServlet {
    private final StatisticsService statisticsService = new StatisticsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            StringBuilder teams = new StringBuilder();
            int position = 1;
            for (TeamStanding standing : statisticsService.getTeamStandings()) {
                teams.append("<tr><td>").append(position++).append("</td><td>")
                        .append(WebHtml.escape(standing.getTeamName())).append("</td><td>")
                        .append(standing.getPlayed()).append("</td><td>").append(standing.getWins())
                        .append("</td><td>").append(standing.getDraws()).append("</td><td>")
                        .append(standing.getLosses()).append("</td><td>").append(standing.getGoalsFor())
                        .append("</td><td>").append(standing.getGoalsAgainst()).append("</td><td>")
                        .append(standing.getPoints()).append("</td></tr>");
            }
            StringBuilder players = new StringBuilder();
            for (PlayerStatistic statistic : statisticsService.getPlayerStatistics()) {
                players.append("<tr><td>").append(WebHtml.escape(statistic.getPlayerName())).append("</td><td>")
                        .append(statistic.getMatchesPlayed()).append("</td><td>").append(statistic.getGoals())
                        .append("</td><td>").append(statistic.getAssists()).append("</td><td>")
                        .append(statistic.getYellowCards()).append("</td><td>")
                        .append(statistic.getRedCards()).append("</td></tr>");
            }
            String body = """
                    <section><h2>Team standings</h2><table><tr><th>Pos</th><th>Team</th><th>Played</th><th>Wins</th><th>Draws</th><th>Losses</th><th>GF</th><th>GA</th><th>Points</th></tr>%s</table></section>
                    <section><h2>Player statistics</h2><table><tr><th>Player</th><th>Games</th><th>Goals</th><th>Assists</th><th>Yellow</th><th>Red</th></tr>%s</table></section>
                    """.formatted(teams, players);
            WebHtml.page(response, "Statistics", body);
        } catch (SQLException exception) {
            WebHtml.page(response, "Statistics", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "</section>");
        }
    }
}

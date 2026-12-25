package com.fms.web;

import com.fms.model.Match;
import com.fms.model.Team;
import com.fms.service.MatchService;
import com.fms.service.TeamService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class MatchServlet extends HttpServlet {
    private final MatchService matchService = new MatchService();
    private final TeamService teamService = new TeamService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            StringBuilder options = new StringBuilder();
            for (Team team : teamService.getAllTeams()) {
                options.append("<option value=\"").append(team.getTeamId()).append("\">")
                        .append(WebHtml.escape(team.getTeamName())).append("</option>");
            }
            StringBuilder rows = new StringBuilder();
            for (Match match : matchService.getAllMatches()) {
                String result = match.getHomeGoals() == null ? "Not played"
                        : match.getHomeGoals() + " - " + match.getAwayGoals();
                rows.append("<tr><td>").append(match.getMatchId()).append("</td><td>")
                        .append(match.getMatchDate()).append("</td><td>")
                        .append(WebHtml.escape(match.getHomeTeamName())).append("</td><td>")
                        .append(WebHtml.escape(match.getAwayTeamName())).append("</td><td>")
                        .append(result).append("</td><td>").append(WebHtml.escape(match.getStatus()))
                        .append("</td><td>");
                if ("SCHEDULED".equals(match.getStatus()) && match.getHomeGoals() == null
                        && match.getAwayGoals() == null) {
                    rows.append("<form method='post'><input type='hidden' name='action' value='cancel'>")
                            .append("<input type='hidden' name='matchId' value='").append(match.getMatchId())
                            .append("'><button>Cancel</button></form>");
                }
                rows.append("</td></tr>");
            }
            String body = """
                    <section><h2>Schedule match</h2><form method="post">
                    <input type="hidden" name="action" value="schedule"><label>Home team</label><select name="homeTeamId" required>%s</select>
                    <label>Away team</label><select name="awayTeamId" required>%s</select><label>Match date</label><input name="matchDate" type="date" required>
                    <button>Schedule match</button></form></section>
                    <section><h2>Record result</h2><form method="post"><input type="hidden" name="action" value="result">
                    <label>Match ID</label><input name="matchId" type="number" min="1" required><label>Home goals</label><input name="homeGoals" type="number" min="0" required>
                    <label>Away goals</label><input name="awayGoals" type="number" min="0" required><button>Record result</button></form></section>
                    <section><h2>Record player performance</h2><form method="post"><input type="hidden" name="action" value="performance">
                    <label>Match ID</label><input name="matchId" type="number" min="1" required><label>Player ID</label><input name="playerId" type="number" min="1" required>
                    <label>Goals</label><input name="goals" type="number" min="0" required><label>Assists</label><input name="assists" type="number" min="0" required>
                    <label>Yellow cards</label><input name="yellowCards" type="number" min="0" required><label>Red cards</label><input name="redCards" type="number" min="0" required>
                    <button>Record performance</button></form></section>
                    <section><h2>Matches</h2><table><tr><th>ID</th><th>Date</th><th>Home</th><th>Away</th><th>Result</th><th>Status</th><th>Action</th></tr>%s</table></section>
                    """.formatted(options, options, rows);
            WebHtml.page(response, "Matches", body);
        } catch (SQLException | IllegalArgumentException exception) {
            WebHtml.page(response, "Matches", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "</section>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String action = request.getParameter("action");
            if ("result".equals(action)) {
                matchService.recordResult(Integer.parseInt(request.getParameter("matchId")),
                        Integer.parseInt(request.getParameter("homeGoals")), Integer.parseInt(request.getParameter("awayGoals")));
            } else if ("cancel".equals(action)) {
                if (!matchService.cancelMatch(Integer.parseInt(request.getParameter("matchId")))) {
                    throw new IllegalArgumentException("Only scheduled matches without results can be cancelled.");
                }
            } else if ("performance".equals(action)) {
                matchService.recordPerformance(Integer.parseInt(request.getParameter("matchId")),
                        Integer.parseInt(request.getParameter("playerId")), Integer.parseInt(request.getParameter("goals")),
                        Integer.parseInt(request.getParameter("assists")), Integer.parseInt(request.getParameter("yellowCards")),
                        Integer.parseInt(request.getParameter("redCards")));
            } else if ("schedule".equals(action)) {
                String date = request.getParameter("matchDate");
                if (date == null || date.isBlank()) throw new IllegalArgumentException("Enter a match date.");
                matchService.schedule(Integer.parseInt(request.getParameter("homeTeamId")),
                        Integer.parseInt(request.getParameter("awayTeamId")), LocalDate.parse(date));
            } else {
                throw new IllegalArgumentException("Unknown form action.");
            }
            response.sendRedirect("/matches");
        } catch (NumberFormatException exception) {
            WebHtml.page(response, "Match", "<section class='error'>Enter a whole number in each required numeric field. <a href='/matches'>Back</a></section>");
        } catch (java.time.format.DateTimeParseException exception) {
            WebHtml.page(response, "Matches", "<section class='error'>Enter a valid match date. <a href='/matches'>Back</a></section>");
        } catch (SQLException | IllegalArgumentException exception) {
            WebHtml.page(response, "Matches", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "<br><a href='/matches'>Back</a></section>");
        }
    }
}

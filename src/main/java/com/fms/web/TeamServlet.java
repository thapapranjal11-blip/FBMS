package com.fms.web;

import com.fms.model.Player;
import com.fms.model.Team;
import com.fms.service.PlayerService;
import com.fms.service.TeamService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class TeamServlet extends HttpServlet {
    private final TeamService teamService = new TeamService();
    private final PlayerService playerService = new PlayerService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String query = request.getParameter("q");
            List<Team> teams = query == null || query.isBlank()
                    ? teamService.getAllTeams() : teamService.searchTeams(query);
            StringBuilder teamOptions = new StringBuilder();
            StringBuilder batchRows = new StringBuilder();
            StringBuilder rows = new StringBuilder();
            for (Team team : teams) {
                teamOptions.append("<option value=\"").append(team.getTeamId()).append("\">")
                        .append(WebHtml.escape(team.getTeamName())).append("</option>");
                int playerCount = playerService.getPlayersByTeam(team.getTeamId()).size();
                rows.append("<tr><td>").append(team.getTeamId()).append("</td><td>")
                        .append(WebHtml.escape(team.getTeamName())).append("</td><td>")
                        .append(WebHtml.escape(team.getCity())).append("</td><td>")
                        .append(playerCount).append("</td><td>")
                        .append("<a href='/teams?viewPlayers=").append(team.getTeamId()).append("'>View players</a>")
                        .append("</td><td><form method='post'><input type='hidden' name='action' value='deleteTeam'>")
                        .append("<input type='hidden' name='teamId' value='").append(team.getTeamId())
                        .append("'><button>Delete</button></form></td></tr>");
            }
            for (int i = 1; i <= 11; i++) {
                batchRows.append("<tr><td>").append(i).append("</td><td><input name='name")
                        .append(i).append("' maxlength='100'></td><td><input name='age")
                        .append(i).append("' type='number' min='16' max='50'></td><td><input name='position")
                        .append(i).append("' maxlength='30'></td><td><input name='jerseyNo")
                        .append(i).append("' type='number' min='1' max='99'></td></tr>");
            }

            String playersSection = "";
            String viewPlayers = request.getParameter("viewPlayers");
            if (viewPlayers != null) {
                int teamId = Integer.parseInt(viewPlayers);
                StringBuilder playerRows = new StringBuilder();
                for (Player player : playerService.getPlayersByTeam(teamId)) {
                    playerRows.append("<tr><td>").append(player.getPlayerId()).append("</td><td>")
                            .append(WebHtml.escape(player.getName())).append("</td><td>")
                            .append(player.getAge()).append("</td><td>")
                            .append(WebHtml.escape(player.getPosition())).append("</td><td>")
                            .append(player.getJerseyNo()).append("</td></tr>");
                }
                playersSection = "<section><h2>Players in team " + teamId + "</h2>"
                        + "<table><tr><th>ID</th><th>Name</th><th>Age</th><th>Position</th><th>Jersey</th></tr>"
                        + playerRows + "</table></section>";
            }

            String body = """
                    <section><h2>Create team</h2><form method="post">
                    <input type="hidden" name="action" value="createTeam">
                    <label>Team name</label><input name="teamName" required maxlength="100">
                    <label>City</label><input name="city" required maxlength="100"><button>Create team</button></form></section>
                    <section><h2>Add up to 11 players to a team</h2><form method="post">
                    <input type="hidden" name="action" value="batchAddPlayers"><label>Team</label>
                    <select name="teamId" required>%s</select>
                    <table><tr><th>#</th><th>Name</th><th>Age</th><th>Position</th><th>Jersey</th></tr>%s</table>
                    <p>Leave a row empty to stop adding players.</p><button>Add players</button></form></section>
                    <section><h2>Search teams</h2><form method="get"><input name="q" placeholder="Team name or city"><button>Search</button></form></section>
                    <section><h2>Teams</h2><table><tr><th>ID</th><th>Name</th><th>City</th><th>Players</th><th>View</th><th>Action</th></tr>%s</table></section>
                    %s
                    """.formatted(teamOptions, batchRows, rows, playersSection);
            WebHtml.page(response, "Teams", body);
        } catch (SQLException | IllegalArgumentException exception) {
            WebHtml.page(response, "Teams", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "</section>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String action = request.getParameter("action");
            if ("batchAddPlayers".equals(action)) {
                int teamId = Integer.parseInt(request.getParameter("teamId"));
                for (int i = 1; i <= 11; i++) {
                    String name = request.getParameter("name" + i);
                    if (name == null || name.isBlank() || name.trim().equals("0")) break;
                    playerService.addPlayer(name, Integer.parseInt(request.getParameter("age" + i)),
                            request.getParameter("position" + i), Integer.parseInt(request.getParameter("jerseyNo" + i)), teamId);
                }
            } else if ("deleteTeam".equals(action)) {
                if (!teamService.deleteTeam(Integer.parseInt(request.getParameter("teamId")))) {
                    throw new IllegalArgumentException("Team not found or still linked to players or matches.");
                }
            } else if ("createTeam".equals(action)) {
                teamService.addTeam(request.getParameter("teamName"), request.getParameter("city"));
            } else {
                throw new IllegalArgumentException("Unknown form action.");
            }
            response.sendRedirect("/teams");
        } catch (NumberFormatException exception) {
            WebHtml.page(response, "Team", "<section class='error'>Enter a whole number in each required numeric field. <a href='/teams'>Back</a></section>");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            WebHtml.page(response, "Teams", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "<br><a href='/teams'>Back</a></section>");
        }
    }
}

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

public class PlayerServlet extends HttpServlet {
    private final PlayerService playerService = new PlayerService();
    private final TeamService teamService = new TeamService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<Team> teams = teamService.getAllTeams();
            StringBuilder teamOptions = new StringBuilder();
            for (Team team : teams) {
                teamOptions.append("<option value=\"").append(team.getTeamId()).append("\">")
                        .append(WebHtml.escape(team.getTeamName())).append("</option>");
            }
            String query = request.getParameter("q");
            List<Player> players = query == null || query.isBlank()
                    ? playerService.getAllPlayers() : playerService.searchPlayers(query);
            StringBuilder rows = new StringBuilder();
            for (Player player : players) {
                rows.append("<tr><td>").append(player.getPlayerId()).append("</td><td>")
                        .append(WebHtml.escape(player.getName())).append("</td><td>")
                        .append(player.getAge()).append("</td><td>")
                        .append(WebHtml.escape(player.getPosition())).append("</td><td>")
                        .append(player.getJerseyNo()).append("</td><td>")
                        .append(WebHtml.escape(player.getTeamName())).append("</td><td>")
                        .append(player.isBanned() ? "BANNED" : "ACTIVE").append("</td></tr>");
            }
            String body = """
                    <section><h2>Add player</h2>%s</section>
                    <section><h2>Update player</h2>%s</section>
                    <section><h2>Player actions</h2>
                    <form method="post"><input type="hidden" name="action" value="delete">
                    <label>Player ID to delete</label><input name="playerId" type="number" min="1" required><button>Delete player</button></form>
                    <form method="post"><input type="hidden" name="action" value="ban">
                    <label>Player ID to ban</label><input name="playerId" type="number" min="1" required>
                    <label>Ban duration in days</label><input name="days" type="number" min="1" max="3650" required><button>Ban player</button></form>
                    <form method="post"><input type="hidden" name="action" value="unban">
                    <label>Player ID to unban</label><input name="playerId" type="number" min="1" required><button>Unban player</button></form></section>
                    <section><h2>Search players</h2><form method="get"><input name="q" placeholder="Name, position or team"><button>Search</button></form></section>
                    <section><h2>Players</h2><table><tr><th>ID</th><th>Name</th><th>Age</th><th>Position</th><th>Jersey</th><th>Team</th><th>Status</th></tr>%s</table></section>
                    """.formatted(playerForm(teamOptions.toString(), "add"), playerForm(teamOptions.toString(), "update"), rows);
            WebHtml.page(response, "Players", body);
        } catch (SQLException | IllegalArgumentException exception) {
            WebHtml.page(response, "Players", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "</section>");
        }
    }

    private String playerForm(String teamOptions, String action) {
        String id = "update".equals(action)
                ? "<label>Player ID</label><input name='playerId' type='number' min='1' required>" : "";
        String button = "update".equals(action) ? "Update player" : "Add player";
        return "<form method='post'><input type='hidden' name='action' value='" + action + "'>" + id
                + "<label>Name</label><input name='name' required maxlength='100'>"
                + "<label>Age</label><input name='age' type='number' min='16' max='50' required>"
                + "<label>Position</label><input name='position' required maxlength='30'>"
                + "<label>Jersey number</label><input name='jerseyNo' type='number' min='1' max='99' required>"
                + "<label>Team</label><select name='teamId' required>" + teamOptions + "</select>"
                + "<button>" + button + "</button></form>";
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String action = request.getParameter("action");
            int playerId = request.getParameter("playerId") == null ? 0 : Integer.parseInt(request.getParameter("playerId"));
            if ("update".equals(action)) {
                if (!playerService.updatePlayer(playerId, request.getParameter("name"), Integer.parseInt(request.getParameter("age")),
                        request.getParameter("position"), Integer.parseInt(request.getParameter("jerseyNo")),
                        Integer.parseInt(request.getParameter("teamId")))) {
                    throw new IllegalArgumentException("Player not found.");
                }
            } else if ("delete".equals(action)) {
                if (!playerService.deletePlayer(playerId)) {
                    throw new IllegalArgumentException("Player not found.");
                }
            } else if ("ban".equals(action)) {
                if (!playerService.banPlayer(playerId, Integer.parseInt(request.getParameter("days")))) {
                    throw new IllegalArgumentException("Player not found.");
                }
            } else if ("unban".equals(action)) {
                if (!playerService.unbanPlayer(playerId)) {
                    throw new IllegalArgumentException("Player not found.");
                }
            } else if ("add".equals(action)) {
                playerService.addPlayer(request.getParameter("name"), Integer.parseInt(request.getParameter("age")),
                        request.getParameter("position"), Integer.parseInt(request.getParameter("jerseyNo")),
                        Integer.parseInt(request.getParameter("teamId")));
            } else {
                throw new IllegalArgumentException("Unknown form action.");
            }
            response.sendRedirect("/players");
        } catch (NumberFormatException exception) {
            WebHtml.page(response, "Player", "<section class='error'>Enter a whole number in each required numeric field. <a href='/players'>Back</a></section>");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            WebHtml.page(response, "Players", "<section class='error'>Error: " + WebHtml.escape(exception.getMessage()) + "<br><a href='/players'>Back</a></section>");
        }
    }
}

package com.fms.ui;

import com.fms.model.Player;
import com.fms.model.Team;
import com.fms.model.Match;
import com.fms.model.PlayerStatistic;
import com.fms.model.TeamStanding;
import com.fms.service.MatchService;
import com.fms.service.PlayerService;
import com.fms.service.StatisticsService;
import com.fms.service.TeamService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final PlayerService playerService = new PlayerService();
    private final TeamService teamService = new TeamService();
    private final MatchService matchService = new MatchService();
    private final StatisticsService statisticsService = new StatisticsService();

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            switch (scanner.nextLine().trim()) {
                case "1" -> playerMenu();
                case "2" -> teamMenu();
                case "3" -> matchMenu();
                case "4" -> statisticsMenu();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void playerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PLAYER MANAGEMENT ---");
            System.out.println("1. Add player");
            System.out.println("2. View all players");
            System.out.println("3. Search players");
            System.out.println("4. Update player");
            System.out.println("5. Delete player");
            System.out.println("6. Ban player for time");
            System.out.println("7. Unban player");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> addPlayer();
                case "2" -> displayPlayers(getAllPlayers());
                case "3" -> searchPlayers();
                case "4" -> updatePlayer();
                case "5" -> deletePlayer();
                case "6" -> banPlayer();
                case "7" -> unbanPlayer();
                case "0" -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void teamMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TEAM MANAGEMENT ---");
            System.out.println("1. Create team");
            System.out.println("2. View all teams");
            System.out.println("3. Search teams");
            System.out.println("4. Add player to team");
            System.out.println("5. View team players");
            System.out.println("6. Delete team");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> addTeam();
                case "2" -> displayTeams(getAllTeams());
                case "3" -> searchTeams();
                case "4" -> addPlayerToTeam();
                case "5" -> viewTeamPlayers();
                case "6" -> deleteTeam();
                case "0" -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void addTeam() {
        try {
            System.out.println("\nCreate Team");
            System.out.print("Team name: ");
            String teamName = scanner.nextLine().trim();
            System.out.print("City: ");
            String city = scanner.nextLine().trim();
            teamService.addTeam(teamName, city);
            System.out.println("Team created successfully.");
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void matchMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- MATCH MANAGEMENT ---");
            System.out.println("1. Schedule match");
            System.out.println("2. View matches");
            System.out.println("3. Record match result");
            System.out.println("4. Record player performance");
            System.out.println("5. Cancel match");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> scheduleMatch();
                case "2" -> displayMatches(getAllMatches());
                case "3" -> recordMatchResult();
                case "4" -> recordPlayerPerformance();
                case "5" -> cancelMatch();
                case "0" -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void scheduleMatch() {
        try {
            int homeTeamId = readInt("Home team ID: ");
            int awayTeamId = readInt("Away team ID: ");
            LocalDate date = readDate("Match date (YYYY-MM-DD): ");
            matchService.schedule(homeTeamId, awayTeamId, date);
            System.out.println("Match scheduled successfully.");
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void recordMatchResult() {
        try {
            int matchId = readInt("Match ID: ");
            int homeGoals = readInt("Home goals: ");
            int awayGoals = readInt("Away goals: ");
            matchService.recordResult(matchId, homeGoals, awayGoals);
            System.out.println("Match result recorded. Team statistics were updated.");
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void recordPlayerPerformance() {
        try {
            int matchId = readInt("Match ID: ");
            int playerId = readInt("Player ID: ");
            int goals = readInt("Goals: ");
            int assists = readInt("Assists: ");
            int yellowCards = readInt("Yellow cards: ");
            int redCards = readInt("Red cards: ");
            matchService.recordPerformance(matchId, playerId, goals, assists, yellowCards, redCards);
            System.out.println("Player performance recorded. Player statistics were updated.");
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void cancelMatch() {
        try {
            int matchId = readInt("Match ID: ");
            System.out.print("Cancel this match? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                boolean cancelled = matchService.cancelMatch(matchId);
                System.out.println(cancelled
                        ? "Match cancelled successfully."
                        : "Match not found, already cancelled, or already completed.");
            }
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private List<Match> getAllMatches() {
        try {
            return matchService.getAllMatches();
        } catch (SQLException exception) {
            printError(exception);
            return null;
        }
    }

    private void displayMatches(List<Match> matches) {
        if (matches == null) return;
        if (matches.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        System.out.printf("%-4s %-12s %-22s %-22s %-12s %-12s%n",
                "ID", "Date", "Home Team", "Away Team", "Result", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        for (Match match : matches) {
            String result = match.getHomeGoals() == null
                    ? "Not played"
                    : match.getHomeGoals() + " - " + match.getAwayGoals();
            System.out.printf("%-4d %-12s %-22s %-22s %-12s %-12s%n", match.getMatchId(),
                    match.getMatchDate(), match.getHomeTeamName(), match.getAwayTeamName(),
                    result, match.getStatus());
        }
    }

    private void statisticsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- STATISTICS & REPORTS ---");
            System.out.println("1. Team standings");
            System.out.println("2. Player statistics");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> displayStandings();
                case "2" -> displayPlayerStatistics();
                case "0" -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void displayStandings() {
        try {
            List<TeamStanding> standings = statisticsService.getTeamStandings();
            if (standings.isEmpty()) {
                System.out.println("No teams found.");
                return;
            }
            System.out.printf("%-4s %-22s %-5s %-5s %-5s %-5s %-6s %-6s %-6s%n",
                    "Pos", "Team", "P", "W", "D", "L", "GF", "GA", "Pts");
            int position = 1;
            for (TeamStanding standing : standings) {
                System.out.printf("%-4d %-22s %-5d %-5d %-5d %-5d %-6d %-6d %-6d%n",
                        position++, standing.getTeamName(), standing.getPlayed(), standing.getWins(),
                        standing.getDraws(), standing.getLosses(), standing.getGoalsFor(),
                        standing.getGoalsAgainst(), standing.getPoints());
            }
        } catch (SQLException exception) {
            printError(exception);
        }
    }

    private void displayPlayerStatistics() {
        try {
            List<PlayerStatistic> statistics = statisticsService.getPlayerStatistics();
            if (statistics.isEmpty()) {
                System.out.println("No player statistics found.");
                return;
            }
            System.out.printf("%-22s %-6s %-6s %-7s %-8s %-5s%n",
                    "Player", "Games", "Goals", "Assists", "Yellow", "Red");
            for (PlayerStatistic statistic : statistics) {
                System.out.printf("%-22s %-6d %-6d %-7d %-8d %-5d%n",
                        statistic.getPlayerName(), statistic.getMatchesPlayed(), statistic.getGoals(),
                        statistic.getAssists(), statistic.getYellowCards(), statistic.getRedCards());
            }
        } catch (SQLException exception) {
            printError(exception);
        }
    }

    private void searchTeams() {
        try {
            System.out.print("Search team name or city: ");
            displayTeams(teamService.searchTeams(scanner.nextLine().trim()));
        } catch (SQLException exception) {
            printError(exception);
        }
    }

    private void deleteTeam() {
        try {
            int teamId = readInt("Team ID: ");
            System.out.print("Delete this team? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                boolean deleted = teamService.deleteTeam(teamId);
                System.out.println(deleted
                        ? "Team deleted successfully."
                        : "Team not found or still has players/matches.");
            }
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void addPlayerToTeam() {
        int addedPlayers = 0;
        System.out.println("\nAdd Players to Team");
        System.out.println("You can add up to 11 players. Enter 0 for the name to finish.");

        while (addedPlayers < 11) {
            try {
                System.out.println("\nEnter player details");
                System.out.print("Name (or 0 to finish): ");
                String name = scanner.nextLine().trim();
                if (name.equals("0")) {
                    break;
                }

                int age = readInt("Age: ");
                System.out.print("Position: ");
                String position = scanner.nextLine().trim();
                int jerseyNo = readInt("Jersey number: ");
                int teamId = readInt("Team ID: ");
                playerService.addPlayer(name, age, position, jerseyNo, teamId);
                addedPlayers++;
                System.out.println("Player added to team successfully.");
            } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
                printError(exception);
                System.out.println("Please enter this player again, or enter 0 at the name prompt to stop.");
            }
        }

        System.out.println("Player entry finished. Players added: " + addedPlayers);
    }

    private void viewTeamPlayers() {
        try {
            int teamId = readInt("Team ID: ");
            displayPlayers(playerService.getPlayersByTeam(teamId));
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private List<Team> getAllTeams() {
        try {
            return teamService.getAllTeams();
        } catch (SQLException exception) {
            printError(exception);
            return null;
        }
    }

    private void displayTeams(List<Team> teams) {
        if (teams == null) return;
        if (teams.isEmpty()) {
            System.out.println("No teams found.");
            return;
        }
        System.out.printf("%-4s %-25s %-20s%n", "ID", "Team Name", "City");
        System.out.println("------------------------------------------------");
        for (Team team : teams) {
            System.out.printf("%-4d %-25s %-20s%n",
                    team.getTeamId(), team.getTeamName(), team.getCity());
        }
    }

    private void addPlayer() {
        try {
            System.out.println("\nAdd Player");
            PlayerInput input = readPlayerInput();
            playerService.addPlayer(input.name, input.age, input.position, input.jerseyNo, input.teamId);
            System.out.println("Player added successfully.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            printError(exception);
        }
    }

    private void searchPlayers() {
        try {
            System.out.print("Search name, position, or team: ");
            displayPlayers(playerService.searchPlayers(scanner.nextLine().trim()));
        } catch (SQLException exception) {
            printError(exception);
        }
    }

    private void updatePlayer() {
        try {
            int playerId = readInt("Player ID: ");
            PlayerInput input = readPlayerInput();
            boolean updated = playerService.updatePlayer(playerId, input.name, input.age,
                    input.position, input.jerseyNo, input.teamId);
            System.out.println(updated ? "Player updated successfully." : "Player not found.");
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void deletePlayer() {
        try {
            int playerId = readInt("Player ID: ");
            System.out.print("Delete this player? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println(playerService.deletePlayer(playerId)
                        ? "Player deleted successfully." : "Player not found.");
            }
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void banPlayer() {
        try {
            int playerId = readInt("Player ID: ");
            int days = readInt("Ban duration in days: ");
            System.out.print("Ban this player? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println(playerService.banPlayer(playerId, days)
                        ? "Player banned until " + java.time.LocalDate.now().plusDays(days) + "."
                        : "Player not found.");
            }
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private void unbanPlayer() {
        try {
            int playerId = readInt("Player ID: ");
            System.out.print("Unban this player? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println(playerService.unbanPlayer(playerId)
                        ? "Player unbanned successfully." : "Player not found.");
            }
        } catch (SQLException | IllegalArgumentException exception) {
            printError(exception);
        }
    }

    private PlayerInput readPlayerInput() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        int age = readInt("Age: ");
        System.out.print("Position: ");
        String position = scanner.nextLine().trim();
        int jerseyNo = readInt("Jersey number: ");
        int teamId = readInt("Team ID: ");
        return new PlayerInput(name, age, position, jerseyNo, teamId);
    }

    private List<Player> getAllPlayers() {
        try {
            return playerService.getAllPlayers();
        } catch (SQLException exception) {
            printError(exception);
            return null;
        }
    }

    private void displayPlayers(List<Player> players) {
        if (players == null) return;
        if (players.isEmpty()) {
            System.out.println("No players found.");
            return;
        }
        System.out.printf("%-4s %-20s %-5s %-15s %-8s %-20s %-8s%n",
                "ID", "Name", "Age", "Position", "Jersey", "Team", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        for (Player player : players) {
            System.out.printf("%-4d %-20s %-5d %-15s %-8d %-20s %-8s%n",
                    player.getPlayerId(), player.getName(), player.getAge(), player.getPosition(),
                    player.getJerseyNo(), player.getTeamName(), player.isBanned() ? "BANNED" : "ACTIVE");
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        try {
            return LocalDate.parse(scanner.nextLine().trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Date must use YYYY-MM-DD format.");
        }
    }

    private void printMenu() {
        System.out.println("\n====================================");
        System.out.println("       FOOTBALL MANAGEMENT");
        System.out.println("====================================");
        System.out.println("1. Player Management");
        System.out.println("2. Team Management");
        System.out.println("3. Match Management");
        System.out.println("4. Statistics & Reports");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private void showComingSoon(String module) {
        System.out.println(module + " is ready for implementation in the next module.");
    }

    private void printError(Exception exception) {
        System.out.println("Error: " + exception.getMessage());
    }

    private record PlayerInput(String name, int age, String position, int jerseyNo, int teamId) {
    }
}

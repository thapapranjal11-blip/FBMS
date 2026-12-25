CREATE DATABASE IF NOT EXISTS football_management;
USE football_management;

CREATE TABLE IF NOT EXISTS teams (
    team_id INT PRIMARY KEY AUTO_INCREMENT,
    team_name VARCHAR(100) NOT NULL UNIQUE,
    city VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS players (
    player_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    age TINYINT UNSIGNED NOT NULL,
    position VARCHAR(30) NOT NULL,
    jersey_no TINYINT UNSIGNED NOT NULL,
    team_id INT NOT NULL,
    banned BOOLEAN NOT NULL DEFAULT FALSE,
    banned_until DATE NULL,
    CONSTRAINT fk_players_team FOREIGN KEY (team_id) REFERENCES teams(team_id),
    CONSTRAINT uq_team_jersey UNIQUE (team_id, jersey_no)
);

CREATE TABLE IF NOT EXISTS matches (
    match_id INT PRIMARY KEY AUTO_INCREMENT,
    home_team_id INT NOT NULL,
    away_team_id INT NOT NULL,
    match_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT fk_matches_home FOREIGN KEY (home_team_id) REFERENCES teams(team_id),
    CONSTRAINT fk_matches_away FOREIGN KEY (away_team_id) REFERENCES teams(team_id)
);

CREATE TABLE IF NOT EXISTS match_results (
    result_id INT PRIMARY KEY AUTO_INCREMENT,
    match_id INT NOT NULL UNIQUE,
    home_goals INT UNSIGNED NOT NULL DEFAULT 0,
    away_goals INT UNSIGNED NOT NULL DEFAULT 0,
    CONSTRAINT fk_results_match FOREIGN KEY (match_id) REFERENCES matches(match_id)
);

CREATE TABLE IF NOT EXISTS player_performance (
    performance_id INT PRIMARY KEY AUTO_INCREMENT,
    match_id INT NOT NULL,
    player_id INT NOT NULL,
    goals INT UNSIGNED NOT NULL DEFAULT 0,
    assists INT UNSIGNED NOT NULL DEFAULT 0,
    yellow_cards INT UNSIGNED NOT NULL DEFAULT 0,
    red_cards INT UNSIGNED NOT NULL DEFAULT 0,
    CONSTRAINT fk_performance_match FOREIGN KEY (match_id) REFERENCES matches(match_id),
    CONSTRAINT fk_performance_player FOREIGN KEY (player_id) REFERENCES players(player_id),
    CONSTRAINT uq_match_player UNIQUE (match_id, player_id)
);

CREATE TABLE IF NOT EXISTS team_statistics (
    team_id INT PRIMARY KEY,
    played INT UNSIGNED NOT NULL DEFAULT 0,
    wins INT UNSIGNED NOT NULL DEFAULT 0,
    draws INT UNSIGNED NOT NULL DEFAULT 0,
    losses INT UNSIGNED NOT NULL DEFAULT 0,
    goals_for INT UNSIGNED NOT NULL DEFAULT 0,
    goals_against INT UNSIGNED NOT NULL DEFAULT 0,
    points INT UNSIGNED NOT NULL DEFAULT 0,
    CONSTRAINT fk_team_stats_team FOREIGN KEY (team_id) REFERENCES teams(team_id)
);

CREATE TABLE IF NOT EXISTS player_statistics (
    player_id INT PRIMARY KEY,
    matches_played INT UNSIGNED NOT NULL DEFAULT 0,
    goals INT UNSIGNED NOT NULL DEFAULT 0,
    assists INT UNSIGNED NOT NULL DEFAULT 0,
    yellow_cards INT UNSIGNED NOT NULL DEFAULT 0,
    red_cards INT UNSIGNED NOT NULL DEFAULT 0,
    CONSTRAINT fk_player_stats_player FOREIGN KEY (player_id) REFERENCES players(player_id)
);

DROP TRIGGER IF EXISTS before_player_insert;
DROP TRIGGER IF EXISTS before_match_insert;
DROP TRIGGER IF EXISTS after_result_insert;
DROP TRIGGER IF EXISTS after_performance_insert;

DELIMITER $$

CREATE TRIGGER before_player_insert
BEFORE INSERT ON players
FOR EACH ROW
BEGIN
    IF NEW.age < 16 OR NEW.age > 50 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Player age must be between 16 and 50';
    END IF;
    IF NEW.jersey_no < 1 OR NEW.jersey_no > 99 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jersey number must be between 1 and 99';
    END IF;
END$$

CREATE TRIGGER before_match_insert
BEFORE INSERT ON matches
FOR EACH ROW
BEGIN
    IF NEW.home_team_id = NEW.away_team_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A team cannot play against itself';
    END IF;
END$$

CREATE TRIGGER after_result_insert
AFTER INSERT ON match_results
FOR EACH ROW
BEGIN
    DECLARE home_id INT;
    DECLARE away_id INT;
    SELECT home_team_id, away_team_id INTO home_id, away_id
    FROM matches WHERE match_id = NEW.match_id;

    INSERT INTO team_statistics (team_id) VALUES (home_id), (away_id)
    ON DUPLICATE KEY UPDATE team_id = team_id;

    UPDATE team_statistics
    SET played = played + 1,
        goals_for = goals_for + NEW.home_goals,
        goals_against = goals_against + NEW.away_goals,
        wins = wins + IF(NEW.home_goals > NEW.away_goals, 1, 0),
        draws = draws + IF(NEW.home_goals = NEW.away_goals, 1, 0),
        losses = losses + IF(NEW.home_goals < NEW.away_goals, 1, 0),
        points = points + IF(NEW.home_goals > NEW.away_goals, 3,
                             IF(NEW.home_goals = NEW.away_goals, 1, 0))
    WHERE team_id = home_id;

    UPDATE team_statistics
    SET played = played + 1,
        goals_for = goals_for + NEW.away_goals,
        goals_against = goals_against + NEW.home_goals,
        wins = wins + IF(NEW.away_goals > NEW.home_goals, 1, 0),
        draws = draws + IF(NEW.home_goals = NEW.away_goals, 1, 0),
        losses = losses + IF(NEW.away_goals < NEW.home_goals, 1, 0),
        points = points + IF(NEW.away_goals > NEW.home_goals, 3,
                             IF(NEW.home_goals = NEW.away_goals, 1, 0))
    WHERE team_id = away_id;
END$$

CREATE TRIGGER after_performance_insert
AFTER INSERT ON player_performance
FOR EACH ROW
BEGIN
    INSERT INTO player_statistics (player_id) VALUES (NEW.player_id)
    ON DUPLICATE KEY UPDATE player_id = player_id;

    UPDATE player_statistics
    SET matches_played = matches_played + 1,
        goals = goals + NEW.goals,
        assists = assists + NEW.assists,
        yellow_cards = yellow_cards + NEW.yellow_cards,
        red_cards = red_cards + NEW.red_cards
    WHERE player_id = NEW.player_id;
END$$

DELIMITER ;

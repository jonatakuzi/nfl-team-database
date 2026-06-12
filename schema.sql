-- NFL Team Database Schema
-- Run this script to initialize the MySQL database before launching the app.

CREATE DATABASE IF NOT EXISTS nfl_db;
USE nfl_db;

-- Teams table
CREATE TABLE IF NOT EXISTS teams (
    team_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    city        VARCHAR(100) NOT NULL,
    conference  ENUM('AFC', 'NFC') NOT NULL,
    division    ENUM('North', 'South', 'East', 'West') NOT NULL,
    stadium     VARCHAR(150),
    head_coach  VARCHAR(100),
    founded     INT
);

-- Players table
CREATE TABLE IF NOT EXISTS players (
    player_id   INT AUTO_INCREMENT PRIMARY KEY,
    team_id     INT NOT NULL,
    first_name  VARCHAR(50) NOT NULL,
    last_name   VARCHAR(50) NOT NULL,
    position    VARCHAR(10) NOT NULL,
    jersey_num  INT,
    age         INT,
    years_exp   INT DEFAULT 0,
    FOREIGN KEY (team_id) REFERENCES teams(team_id) ON DELETE CASCADE
);

-- Sample data — AFC teams
INSERT INTO teams (name, city, conference, division, stadium, head_coach, founded) VALUES
('Patriots',  'New England',  'AFC', 'East',  'Gillette Stadium',     'Jerod Mayo',    1960),
('Dolphins',  'Miami',        'AFC', 'East',  'Hard Rock Stadium',    'Mike McDaniel', 1966),
('Bills',     'Buffalo',      'AFC', 'East',  'Highmark Stadium',     'Sean McDermott',1960),
('Jets',      'New York',     'AFC', 'East',  'MetLife Stadium',      'Robert Saleh',  1960),
('Ravens',    'Baltimore',    'AFC', 'North', 'M&T Bank Stadium',     'John Harbaugh', 1996),
('Steelers',  'Pittsburgh',   'AFC', 'North', 'Acrisure Stadium',     'Mike Tomlin',   1933),
('Browns',    'Cleveland',    'AFC', 'North', 'Cleveland Browns Stadium','Kevin Stefanski',1946),
('Bengals',   'Cincinnati',   'AFC', 'North', 'Paycor Stadium',       'Zac Taylor',    1968),
('Chiefs',    'Kansas City',  'AFC', 'West',  'Arrowhead Stadium',    'Andy Reid',     1960),
('Raiders',   'Las Vegas',    'AFC', 'West',  'Allegiant Stadium',    'Antonio Pierce',1960),
('Chargers',  'Los Angeles',  'AFC', 'West',  'SoFi Stadium',         'Jim Harbaugh',  1960),
('Broncos',   'Denver',       'AFC', 'West',  'Empower Field',        'Sean Payton',   1960),
('Titans',    'Tennessee',    'AFC', 'South', 'Nissan Stadium',       'Brian Callahan',1960),
('Colts',     'Indianapolis', 'AFC', 'South', 'Lucas Oil Stadium',    'Shane Steichen',1953),
('Texans',    'Houston',      'AFC', 'South', 'NRG Stadium',          'DeMeco Ryans',  2002),
('Jaguars',   'Jacksonville', 'AFC', 'South', 'EverBank Stadium',     'Doug Pederson', 1995);

-- Sample data — NFC teams
INSERT INTO teams (name, city, conference, division, stadium, head_coach, founded) VALUES
('Cowboys',   'Dallas',       'NFC', 'East',  'AT&T Stadium',         'Mike McCarthy', 1960),
('Giants',    'New York',     'NFC', 'East',  'MetLife Stadium',      'Brian Daboll',  1925),
('Eagles',    'Philadelphia', 'NFC', 'East',  'Lincoln Financial Field','Nick Sirianni',1933),
('Commanders','Washington',   'NFC', 'East',  'FedExField',           'Dan Quinn',     1932),
('Lions',     'Detroit',      'NFC', 'North', 'Ford Field',           'Dan Campbell',  1930),
('Packers',   'Green Bay',    'NFC', 'North', 'Lambeau Field',        'Matt LaFleur',  1919),
('Vikings',   'Minnesota',    'NFC', 'North', 'U.S. Bank Stadium',    'Kevin O''Connell',1961),
('Bears',     'Chicago',      'NFC', 'North', 'Soldier Field',        'Matt Eberflus', 1920),
('Buccaneers','Tampa Bay',    'NFC', 'South', 'Raymond James Stadium','Todd Bowles',   1976),
('Saints',    'New Orleans',  'NFC', 'South', 'Caesars Superdome',    'Dennis Allen',  1967),
('Falcons',   'Atlanta',      'NFC', 'South', 'Mercedes-Benz Stadium','Raheem Morris', 1966),
('Panthers',  'Carolina',     'NFC', 'South', 'Bank of America Stadium','Dave Canales', 1995),
('Seahawks',  'Seattle',      'NFC', 'West',  'Lumen Field',          'Mike Macdonald',1976),
('Rams',      'Los Angeles',  'NFC', 'West',  'SoFi Stadium',         'Sean McVay',    1936),
('49ers',     'San Francisco','NFC', 'West',  'Levi''s Stadium',      'Kyle Shanahan', 1946),
('Cardinals', 'Arizona',      'NFC', 'West',  'State Farm Stadium',   'Jonathan Gannon',1898);

-- Sample players
INSERT INTO players (team_id, first_name, last_name, position, jersey_num, age, years_exp) VALUES
(1,  'Drake',   'Maye',      'QB',  10, 22, 0),
(5,  'Lamar',   'Jackson',   'QB',   8, 27, 6),
(9,  'Patrick', 'Mahomes',   'QB',  15, 28, 7),
(17, 'Dak',     'Prescott',  'QB',   4, 30, 8),
(23, 'Jared',   'Goff',      'QB',  16, 29, 8),
(31, 'Brock',   'Purdy',     'QB',  13, 24, 2);
